package com.piratetoken.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.clientboundPlay().register(PirateCutscenePayload.TYPE, PirateCutscenePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(PirateTotemAnimationPayload.TYPE, PirateTotemAnimationPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GoldenDaySyncPayload.TYPE, GoldenDaySyncPayload.STREAM_CODEC);
	}
}
