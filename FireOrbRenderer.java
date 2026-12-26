package com.firewand.client;

import com.firewand.FireOrb;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import static com.firewand.client.Cubes.TAU;

/** A spinning 3D fireball with a comet tail and shards circling its flight path. */
public class FireOrbRenderer extends EntityRenderer<FireOrb, FireOrbRenderer.State> {
	public static class State extends EntityRenderState {
		Vec3 velocity = Vec3.ZERO;
		float power;
	}

	public FireOrbRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FireOrb orb, State state, float partialTick) {
		super.extractRenderState(orb, state, partialTick);
		state.velocity = orb.getDeltaMovement();
		state.power = orb.getPower();
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
		float age = state.ageInTicks;
		// Starts small so it doesn't fill your screen on the first frames.
		float size = (0.8F + 0.8F * state.power) * Math.min(1.0F, (age + 1.0F) / 6.0F);
		float y = 0.175F;

		Vec3 forward = state.velocity.normalize();
		Vec3 helper = Math.abs(forward.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
		Vec3 side = forward.cross(helper).normalize();
		Vec3 up = side.cross(forward);

		// Comet tail, never reaching back past the point it was cast from.
		float travelled = (float) state.velocity.length() * age;
		for (int i = 1; i <= 14; i++) {
			float back = i * 0.17F;
			if (back > travelled) break;
			float t = i / 15.0F;
			float wobble = 0.12F * size * t;
			float wx = Mth.sin(age * 1.3F + i * 1.7F) * wobble;
			float wy = Mth.cos(age * 1.1F + i * 2.3F) * wobble;
			Cubes.draw(poses, nodes,
					(float) (-forward.x * back + side.x * wx + up.x * wy),
					(float) (y - forward.y * back + side.y * wx + up.y * wy),
					(float) (-forward.z * back + side.z * wx + up.z * wy),
					0.22F * size * (1.0F - t), age * 0.4F + i, age * 0.3F + i * 2.0F, Cubes.fire(t, 1.0F - t * 0.5F));
		}

		for (int i = 0; i < 5; i++) {
			float angle = age * 0.7F + i * TAU / 5.0F;
			float a = Mth.cos(angle) * 0.3F * size;
			float b = Mth.sin(angle) * 0.3F * size;
			Cubes.draw(poses, nodes,
					(float) (side.x * a + up.x * b), (float) (y + side.y * a + up.y * b),
					(float) (side.z * a + up.z * b),
					0.08F * size, angle * 2.0F, angle, Cubes.fire(0.25F, 1.0F));
		}

		Cubes.draw(poses, nodes, 0, y, 0, 0.23F * size, age * 0.5F, age * 0.35F, 0xFFFFFFD8);
		Cubes.draw(poses, nodes, 0, y, 0, 0.30F * size, -age * 0.4F, 0.78F, 0x5CFFD548);
		Cubes.draw(poses, nodes, 0, y, 0, 0.42F * size, age * 0.25F, -0.6F, 0x50FF7A14);

		super.submit(state, poses, nodes, camera);
	}
}
