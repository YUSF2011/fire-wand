package com.firewand.client;

import com.firewand.FireBurst;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

import static com.firewand.client.Cubes.TAU;

/** The impact: a flash, a shockwave ring, tumbling embers and rising flames, all real 3D geometry. */
public class FireBurstRenderer extends EntityRenderer<FireBurst, FireBurstRenderer.State> {
	public static class State extends EntityRenderState {
		float radius;
	}

	public FireBurstRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FireBurst burst, State state, float partialTick) {
		super.extractRenderState(burst, state, partialTick);
		state.radius = burst.getRadius();
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
		float p = Math.min(1.0F, state.ageInTicks / FireBurst.LIFETIME);
		float left = 1.0F - p;
		float ease = 1.0F - left * left * left; // fast start, slow finish
		float radius = state.radius;

		// Flash
		float flash = radius * 0.6F * (p < 0.25F ? 0.4F + p * 2.4F : left * 1.33F);
		Cubes.draw(poses, nodes, 0, 0.3F, 0, flash * 0.45F, p * 4.0F, p * 3.0F, Cubes.fire(p * 0.5F, 1.0F));
		Cubes.draw(poses, nodes, 0, 0.3F, 0, flash * 0.75F, -p * 3.0F, 0.78F, Cubes.fire(0.15F, left * 0.6F));
		Cubes.draw(poses, nodes, 0, 0.3F, 0, flash, p * 2.0F, -0.6F, Cubes.fire(0.55F, left * 0.35F));

		// Shockwave ring
		for (int i = 0; i < 32; i++) {
			float angle = i * TAU / 32.0F;
			Cubes.draw(poses, nodes,
					Mth.cos(angle) * radius * ease, 0.1F, Mth.sin(angle) * radius * ease,
					0.36F * left, -angle, p * 5.0F, Cubes.fire(0.2F + p * 0.8F, 1.0F));
		}

		// Embers flung over a dome (golden-angle spacing), falling under gravity
		for (int i = 0; i < 36; i++) {
			float height = (i + 0.5F) / 36.0F;
			float flat = Mth.sqrt(1.0F - height * height);
			float angle = i * 2.39996F;
			float reach = radius * ease * (0.6F + 0.2F * (i % 3));
			Cubes.draw(poses, nodes,
					Mth.cos(angle) * flat * reach, 0.2F + height * reach - 1.4F * p * p, Mth.sin(angle) * flat * reach,
					0.3F * left, p * 9.0F + i, p * 7.0F + i, Cubes.fire(p + (i % 4) * 0.1F, 1.0F));
		}

		// Rising flames
		for (int i = 0; i < 10; i++) {
			float angle = i * TAU / 10.0F + 0.3F;
			float distance = radius * (0.25F + 0.2F * (i % 2));
			for (int j = 0; j < 3; j++) {
				Cubes.draw(poses, nodes,
						Mth.cos(angle) * distance, p * (1.0F + 0.8F * j), Mth.sin(angle) * distance,
						(0.44F - 0.1F * j) * left, p * 6.0F + j, angle, Cubes.fire(j * 0.3F + p * 0.4F, 1.0F));
			}
		}

		super.submit(state, poses, nodes, camera);
	}
}
