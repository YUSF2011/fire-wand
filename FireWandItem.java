package com.firewand;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hold right-click to charge, release to cast. No durability, so it never shows item-break effects. */
public class FireWandItem extends Item {
	private static final int FULL_CHARGE_TICKS = 20;
	private static final int COOLDOWN_TICKS = 20; // the recoil animation in items/fire_wand.json runs on this

	public FireWandItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 72000;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
		int used = getUseDuration(stack, user) - ticksRemaining;
		if (!(level instanceof ServerLevel)) return;

		if (used < FULL_CHARGE_TICKS && used % 5 == 0) {
			level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.FIRE_AMBIENT,
					SoundSource.PLAYERS, 1.0F, 0.8F + used / 20.0F);
		} else if (used == FULL_CHARGE_TICKS) {
			level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.FIRECHARGE_USE,
					SoundSource.PLAYERS, 0.7F, 1.6F);
		}
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int ticksRemaining) {
		if (!(user instanceof Player player)) return false;

		float power = Math.min(1.0F, (getUseDuration(stack, user) - ticksRemaining) / (float) FULL_CHARGE_TICKS);

		if (level instanceof ServerLevel serverLevel) {
			Vec3 look = player.getLookAngle();
			FireOrb orb = new FireOrb(FireWandMod.FIRE_ORB, serverLevel);
			orb.setOwner(player);
			orb.setPos(player.getX(), player.getEyeY() - 0.3, player.getZ());
			orb.setPower(power);
			orb.shoot(look.x, look.y, look.z, 0.9F + 0.9F * power, 0.0F);
			serverLevel.addFreshEntity(orb);
			serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT,
					SoundSource.PLAYERS, 1.0F, 1.4F - 0.5F * power);
		}

		player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
		return true;
	}
}
