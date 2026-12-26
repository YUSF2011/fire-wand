package com.firewand.client;

import com.firewand.FireWandMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** All the fire in this mod is made of these small glowing cubes. No particle engine involved. */
final class Cubes {
	static final float TAU = (float) (Math.PI * 2.0);

	private static final Identifier TEXTURE = FireWandMod.id("textures/entity/glow.png");
	private static final int FULL_BRIGHT = 0xF000F0;

	// Six faces, four corners each, counter-clockwise seen from outside.
	private static final float[][] FACES = {
			{-1, 1, 1, 1, 1, 1, 1, 1, -1, -1, 1, -1},     // top
			{-1, -1, -1, 1, -1, -1, 1, -1, 1, -1, -1, 1}, // bottom
			{-1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1, 1},     // south
			{1, -1, -1, -1, -1, -1, -1, 1, -1, 1, 1, -1}, // north
			{1, -1, 1, 1, -1, -1, 1, 1, -1, 1, 1, 1},     // east
			{-1, -1, -1, -1, -1, 1, -1, 1, 1, -1, 1, -1}  // west
	};
	// Baked-in shading so the cubes read as 3D even though they glow.
	private static final float[] SHADE = {1.0F, 0.7F, 0.9F, 0.9F, 0.8F, 0.8F};

	private Cubes() {
	}

	/** One cube centred on (x, y, z). Angles are in radians. An alpha below 255 gives a see-through glow. */
	static void draw(PoseStack poses, SubmitNodeCollector nodes, float x, float y, float z,
			float size, float yaw, float pitch, int argb) {
		if (size <= 0.001F || (argb >>> 24) < 4) return;

		poses.pushPose();
		poses.translate(x, y, z);
		poses.rotate(Axis.YP, yaw);
		poses.rotate(Axis.XP, pitch);
		float half = size / 2.0F;
		nodes.submitCustomGeometry(poses,
				(argb >>> 24) < 255 ? RenderTypes.eyes(TEXTURE) : RenderTypes.entityCutout(TEXTURE),
				(pose, buffer) -> emit(pose, buffer, half, argb));
		poses.popPose();
	}

	private static void emit(PoseStack.Pose pose, VertexConsumer buffer, float half, int argb) {
		for (int face = 0; face < 6; face++) {
			int r = (int) (((argb >> 16) & 255) * SHADE[face]);
			int g = (int) (((argb >> 8) & 255) * SHADE[face]);
			int b = (int) ((argb & 255) * SHADE[face]);
			float[] c = FACES[face];

			for (int v = 0; v < 4; v++) {
				buffer.addVertex(pose, c[v * 3] * half, c[v * 3 + 1] * half, c[v * 3 + 2] * half)
						.setColor(r, g, b, argb >>> 24)
						.setUv(v == 1 || v == 2 ? 1.0F : 0.0F, v < 2 ? 1.0F : 0.0F)
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(FULL_BRIGHT)
						.setNormal(0.0F, 1.0F, 0.0F);
			}
		}
	}

	/** Yellow when t = 0, orange in the middle, deep red when t = 1. */
	static int fire(float t, float alpha) {
		t = Math.clamp(t, 0.0F, 1.0F);
		int a = (int) (Math.clamp(alpha, 0.0F, 1.0F) * 255);
		int r = t < 0.5F ? 255 : (int) (255 - (t - 0.5F) * 100);
		int g = t < 0.5F ? (int) (240 - t * 220) : (int) (130 - (t - 0.5F) * 200);
		int b = t < 0.5F ? (int) (130 - t * 220) : (int) (20 - (t - 0.5F) * 20);
		return a << 24 | r << 16 | g << 8 | b;
	}
}
