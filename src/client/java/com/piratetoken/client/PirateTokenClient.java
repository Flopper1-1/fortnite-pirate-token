package com.piratetoken.client;

import com.piratetoken.entity.ModEntities;
import com.piratetoken.network.GoldenDaySyncPayload;
import com.piratetoken.network.PirateCutscenePayload;
import com.piratetoken.network.PirateTotemAnimationPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.particles.ParticleTypes;

public class PirateTokenClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GOLD_BOAT, GoldBoatRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(PirateCutscenePayload.TYPE, (payload, context) ->
				context.client().execute(() ->
						context.client().gui.setScreen(new PirateCutsceneScreen(payload.finderName(), payload.variant()))
				)
		);

		ClientPlayNetworking.registerGlobalReceiver(PirateTotemAnimationPayload.TYPE, (payload, context) ->
				context.client().execute(() -> {
					var client = context.client();
					if (client.player != null) {
						client.player.displayItemActivation(payload.displayStack());
						client.particleEngine.createTrackingEmitter(client.player, ParticleTypes.TOTEM_OF_UNDYING, 30);
					}
				})
		);

		ClientPlayNetworking.registerGlobalReceiver(GoldenDaySyncPayload.TYPE, (payload, context) ->
				context.client().execute(() -> GoldenHotbarHudState.setHotbarTier(payload.hotbarTier()))
		);

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
				GoldenHotbarHudState.setHotbarTier(0)
		);
	}
}
