package com.firewand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class FireWandMod implements ModInitializer {
	public static final String MOD_ID = "firewand";

	public static final EntityType<FireOrb> FIRE_ORB = registerEntity("fire_orb",
			EntityType.Builder.<FireOrb>of(FireOrb::new, MobCategory.MISC)
					.sized(0.35F, 0.35F).clientTrackingRange(8).updateInterval(1).fireImmune().noSave());

	// Large box so the explosion isn't culled when its centre leaves the screen.
	public static final EntityType<FireBurst> FIRE_BURST = registerEntity("fire_burst",
			EntityType.Builder.<FireBurst>of(FireBurst::new, MobCategory.MISC)
					.sized(4.0F, 2.0F).clientTrackingRange(8).fireImmune().noSave());

	public static final Item FIRE_WAND = registerWand();

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static <T extends Entity> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static Item registerWand() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id("fire_wand"));
		return Registry.register(BuiltInRegistries.ITEM, key,
				new FireWandItem(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE)));
	}

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(output -> output.accept(FIRE_WAND));
	}
}
