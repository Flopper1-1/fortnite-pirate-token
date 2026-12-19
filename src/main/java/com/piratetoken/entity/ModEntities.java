package com.piratetoken.entity;

import com.piratetoken.PirateTokenMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final ResourceKey<EntityType<?>> GOLD_BOAT_KEY = ResourceKey.create(
			Registries.ENTITY_TYPE,
			PirateTokenMod.id("gold_boat")
	);

	public static final EntityType<GoldBoatEntity> GOLD_BOAT = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			GOLD_BOAT_KEY,
			EntityType.Builder.<GoldBoatEntity>of(GoldBoatEntity::new, MobCategory.MISC)
					.noLootTable()
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10)
					.fireImmune()
					.build(GOLD_BOAT_KEY)
	);

	private ModEntities() {
	}

	public static void register() {
		// Triggers static initialization.
	}
}
