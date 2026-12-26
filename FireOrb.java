package com.firewand;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * The fireball. It extends Projectile directly because vanilla fireballs and thrown items
 * spawn smoke and bubble particles. It also never calls level.explode(), which does the same.
 */
public class FireOrb extends Projectile {
	private static final EntityDataAccessor<Float> POWER =
			SynchedEntityData.defineId(FireOrb.class, EntityDataSerializers.FLOAT);
	private static final int MAX_AGE = 60;

	public FireOrb(EntityType<? extends FireOrb> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(POWER, 0.0F);
	}

	public float getPower() {
		return entityData.get(POWER);
	}

	public void setPower(float power) {
		entityData.set(POWER, power);
	}

	/** Skipping fluid physics also skips the water splash and bubble particles. */
	@Override
	protected boolean updateFluidInteraction() {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	public void tick() {
		super.tick();

		if (level() instanceof ServerLevel serverLevel) {
			if (serverLevel.getFluidState(blockPosition()).is(FluidTags.WATER)) {
				serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH,
						SoundSource.PLAYERS, 0.8F, 1.4F);
				discard();
				return;
			}
			if (tickCount > MAX_AGE) {
				detonate(serverLevel);
				return;
			}
		}

		HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
		if (hit.getType() != HitResult.Type.MISS) {
			setPos(hit.getLocation());
			if (level() instanceof ServerLevel serverLevel) detonate(serverLevel);
			return;
		}

		setPos(position().add(getDeltaMovement()));
	}

	private void detonate(ServerLevel level) {
		float power = getPower();
		float radius = 2.0F + 1.5F * power;
		Entity owner = getOwner();
		DamageSource source = damageSources().indirectMagic(this, owner);

		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
				getBoundingBox().inflate(radius), e -> e.isAlive() && e != owner)) {
			double distance = Math.sqrt(target.distanceToSqr(position()));
			if (distance > radius + 0.5) continue;

			float falloff = (float) Math.max(0.35, 1.0 - distance / (radius + 1.0));
			if (target.hurtServer(level, source, (5.0F + 9.0F * power) * falloff)) {
				target.igniteForSeconds(2.0F + 3.0F * power);
			}
		}

		level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE,
				SoundSource.PLAYERS, 0.8F, 1.3F);

		FireBurst burst = new FireBurst(FireWandMod.FIRE_BURST, level);
		burst.setPos(position());
		burst.setRadius(radius);
		level.addFreshEntity(burst);
		discard();
	}
}
