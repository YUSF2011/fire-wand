package com.firewand;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A short-lived, invisible-hitbox entity whose renderer draws the 3D explosion. */
public class FireBurst extends Entity {
	public static final int LIFETIME = 16;
	private static final EntityDataAccessor<Float> RADIUS =
			SynchedEntityData.defineId(FireBurst.class, EntityDataSerializers.FLOAT);

	public FireBurst(EntityType<? extends FireBurst> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(RADIUS, 2.0F);
	}

	public float getRadius() {
		return entityData.get(RADIUS);
	}

	public void setRadius(float radius) {
		entityData.set(RADIUS, radius);
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide() && tickCount >= LIFETIME) discard();
	}

	@Override
	protected boolean updateFluidInteraction() {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
