package com.piratetoken.network;

import com.piratetoken.PirateTokenMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Triggers a full-screen jackpot cutscene on the client.
 * variant: "pirate_token", "gold_outfit", or "gold_boat".
 */
public record PirateCutscenePayload(String finderName, String variant) implements CustomPacketPayload {
	public static final String VARIANT_PIRATE_TOKEN = "pirate_token";
	public static final String VARIANT_GOLD_OUTFIT = "gold_outfit";
	public static final String VARIANT_GOLD_BOAT = "gold_boat";

	public static final Type<PirateCutscenePayload> TYPE = new Type<>(PirateTokenMod.id("pirate_cutscene"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PirateCutscenePayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8,
			PirateCutscenePayload::finderName,
			ByteBufCodecs.STRING_UTF8,
			PirateCutscenePayload::variant,
			PirateCutscenePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
