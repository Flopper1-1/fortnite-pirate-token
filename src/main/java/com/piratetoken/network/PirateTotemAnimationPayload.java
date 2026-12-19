package com.piratetoken.network;

import com.piratetoken.PirateTokenMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public record PirateTotemAnimationPayload(ItemStack displayStack) implements CustomPacketPayload {
	public static final Type<PirateTotemAnimationPayload> TYPE = new Type<>(PirateTokenMod.id("pirate_totem_animation"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PirateTotemAnimationPayload> STREAM_CODEC = StreamCodec.composite(
			ItemStack.STREAM_CODEC,
			PirateTotemAnimationPayload::displayStack,
			PirateTotemAnimationPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
