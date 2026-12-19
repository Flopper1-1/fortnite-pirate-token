package com.piratetoken;

import com.piratetoken.chest.PirateJackpotEffectManager;
import com.piratetoken.command.PirateTokenCommand;
import com.piratetoken.effect.ModEffects;
import com.piratetoken.entity.ModEntities;
import com.piratetoken.item.ModItems;
import com.piratetoken.network.ModNetworking;
import com.piratetoken.sound.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PirateTokenMod implements ModInitializer {
	public static final String MOD_ID = "piratetoken";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModSounds.register();
		ModEffects.register();
		ModEntities.register();
		ModItems.register();
		ModNetworking.registerPayloads();
		PirateJackpotEffectManager.register();
		PirateTokenCommand.register();
		LOGGER.info("Fortnite Pirate Token mod initialized!");
	}
}
