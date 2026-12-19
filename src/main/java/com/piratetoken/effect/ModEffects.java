package com.piratetoken.effect;

import com.piratetoken.PirateTokenMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;

public final class ModEffects {
	/** 14 minutes in game ticks (14 * 60 seconds * 20 ticks/second = 16,800 ticks). */
	public static final int PIRATE_SHOP_DURATION_TICKS = 14 * 60 * 20;

	public static final Holder<MobEffect> PIRATE_SHOP_ACCESS = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT,
			PirateTokenMod.id("pirate_shop_access"),
			new PirateShopAccessEffect()
	);

	public static final Holder<MobEffect> SUPER_NIGHT_VISION = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT,
			PirateTokenMod.id("super_night_vision"),
			new SuperNightVisionEffect()
	);

	private ModEffects() {
	}

	public static void register() {
		// Triggers static initialization.
	}

	public static boolean hasPirateShopAccess(Player player) {
		return player != null && player.hasEffect(PIRATE_SHOP_ACCESS);
	}
}
