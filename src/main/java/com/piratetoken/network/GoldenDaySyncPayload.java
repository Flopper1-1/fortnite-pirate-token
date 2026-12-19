package com.piratetoken.network;

import com.piratetoken.PirateTokenMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Syncs the current Golden Day hotbar tier (0 = normal, 1 = gold outline, 2 = day 6 shiny+sparkles, 3 = day 7 fire+sparkles).
 */
public record GoldenDaySyncPayload(int hotbarTier) implements CustomPacketPayload {
	public static final Type<GoldenDaySyncPayload> TYPE = new Type<>(PirateTokenMod.id("golden_day_sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, GoldenDaySyncPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			GoldenDaySyncPayload::hotbarTier,
			GoldenDaySyncPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
