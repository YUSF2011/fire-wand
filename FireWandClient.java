package com.firewand.client;

import com.firewand.FireWandMod;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

public class FireWandClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(FireWandMod.FIRE_ORB, FireOrbRenderer::new);
		EntityRenderers.register(FireWandMod.FIRE_BURST, FireBurstRenderer::new);
		SpecialModelRenderers.ID_MAPPER.put(FireWandMod.id("wand_flame"), WandFlameRenderer.Unbaked.MAP_CODEC);
	}
}
