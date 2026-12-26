package com.firewand.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import static com.firewand.client.Cubes.TAU;

/**
 * The animated 3D flame floating in the wand's claw.
 * charge: -0.5 cooling, 0 idle, up to 1 fully charged. flare: 0 none, up to 1 late in the cast blast.
 * Both values are set per animation stage in assets/firewand/items/fire_wand.json.
 */
public class WandFlameRenderer implements NoDataSpecialModelRenderer {
	// Centre of the claw, in block units (model pixels / 16).
	private static final float CX = 0.5F;
	private static final float CY = 14.8F / 16.0F;
	private static final float CZ = 0.5F;

	private final float charge;
	private final float flare;

	private WandFlameRenderer(float charge, float flare) {
		this.charge = charge;
		this.flare = flare;
	}

	@Override
	public void submit(PoseStack poses, SubmitNodeCollector nodes, int light, int overlay, boolean foil, int outline) {
		float time = (Util.getMillis() % 3_600_000L) / 1000.0F;
		float charging = Math.max(0.0F, charge);
		float size = 1.0F + 0.6F * charge;
		float speed = charge > 0.0F ? 2.2F : 1.0F;
		float y = CY + Mth.sin(time * 3.0F) * 0.012F;

		// Core: a tumbling white-hot cube inside two counter-rotating glow shells.
		Cubes.draw(poses, nodes, CX, y, CZ, 0.115F * size, time * 2.5F * speed, time * 1.7F, 0xFFFFFFD8);
		Cubes.draw(poses, nodes, CX, y, CZ, 0.140F * size, -time * 1.8F * speed, 0.78F, 0x5CFFD548);
		Cubes.draw(poses, nodes, CX, y, CZ, 0.185F * size, time * 1.1F * speed, -0.6F, 0x50FF7A14);

		// Flame tongues: cubes that rise, shrink and turn from yellow to red.
		for (int i = 0; i < 8; i++) {
			float p = (time * 1.4F * speed + i / 8.0F) % 1.0F;
			float angle = i * 2.4F + time;
			float spread = 0.045F * size * (1.0F - p);
			Cubes.draw(poses, nodes,
					CX + Mth.cos(angle) * spread, y + 0.03F + p * 0.17F * size, CZ + Mth.sin(angle) * spread,
					0.05F * size * (1.0F - p), angle * 2.0F, p * 3.0F, Cubes.fire(p, 1.0F));
		}

		// Orbiting embers, each with a short trail.
		for (int i = 0; i < 3; i++) {
			for (int tail = 0; tail < 4; tail++) {
				float angle = time * 3.2F * speed + i * TAU / 3.0F - tail * 0.25F;
				Cubes.draw(poses, nodes,
						CX + Mth.cos(angle) * 0.22F, y + Mth.sin(angle + i * 2.0F) * 0.06F,
						CZ + Mth.sin(angle) * 0.22F,
						0.030F * (1.0F - tail * 0.22F), angle * 3.0F, angle, Cubes.fire(tail * 0.3F, 1.0F));
			}
		}

		// Charging: a ring of energy gathers inward; a second ring appears at full charge.
		if (charging > 0.0F) {
			int count = Math.round(12 * charging);
			float radius = 0.30F - 0.12F * charging;
			for (int i = 0; i < count; i++) {
				float angle = time * 4.0F + i * TAU / count;
				Cubes.draw(poses, nodes,
						CX + Mth.cos(angle) * radius, y - 0.08F + Mth.sin(angle) * 0.04F, CZ + Mth.sin(angle) * radius,
						0.035F, angle, angle * 2.0F, Cubes.fire(0.3F, 1.0F));
				if (charging >= 1.0F) {
					Cubes.draw(poses, nodes,
							CX + Mth.cos(-angle) * radius, y + Mth.sin(-angle) * radius, CZ + Mth.sin(angle) * 0.05F,
							0.025F, -angle, angle, Cubes.fire(0.0F, 1.0F));
				}
			}
		}

		// Cast blast: a ring that widens and fades over three animation stages.
		if (flare > 0.0F) {
			float radius = 0.08F + 0.28F * flare;
			Cubes.draw(poses, nodes, CX, y, CZ, 0.36F * (1.1F - flare), time * 6.0F, time * 4.0F, 0x90FFB030);
			for (int i = 0; i < 14; i++) {
				float angle = i * TAU / 14.0F + time;
				Cubes.draw(poses, nodes,
						CX + Mth.cos(angle) * radius, y, CZ + Mth.sin(angle) * radius,
						0.065F * (1.2F - flare), angle, time * 5.0F, Cubes.fire(flare * 0.8F, 1.0F));
			}
		}
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		output.accept(new Vector3f(CX - 0.25F, CY - 0.1F, CZ - 0.25F));
		output.accept(new Vector3f(CX + 0.25F, CY + 0.25F, CZ + 0.25F));
	}

	public record Unbaked(float charge, float flare) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("charge", 0.0F).forGetter(Unbaked::charge),
				Codec.FLOAT.optionalFieldOf("flare", 0.0F).forGetter(Unbaked::flare)
		).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public WandFlameRenderer bake(SpecialModelRenderer.BakingContext context) {
			return new WandFlameRenderer(charge, flare);
		}
	}
}
