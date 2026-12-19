package com.piratetoken.item;

import com.piratetoken.effect.ModEffects;
import com.piratetoken.network.PirateTotemAnimationPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PirateShopAccessItem extends Item {
	public PirateShopAccessItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			ItemStack displayStack = stack.copyWithCount(1);

			serverPlayer.addEffect(new MobEffectInstance(
					ModEffects.PIRATE_SHOP_ACCESS,
					ModEffects.PIRATE_SHOP_DURATION_TICKS,
					0,
					false,
					true,
					true
			));

			// Play the totem-of-undying activation animation on the user's client.
			ServerPlayNetworking.send(serverPlayer, new PirateTotemAnimationPayload(displayStack));

			// Broadcast totem sound & celebratory particles to everyone nearby.
			ServerLevel serverLevel = serverPlayer.level();
			serverLevel.playSound(
					null,
					serverPlayer.getX(),
					serverPlayer.getY(),
					serverPlayer.getZ(),
					SoundEvents.TOTEM_USE,
					SoundSource.PLAYERS,
					1.0F,
					1.0F
			);
			serverLevel.sendParticles(
					ParticleTypes.TOTEM_OF_UNDYING,
					serverPlayer.getX(),
					serverPlayer.getY() + 1.0,
					serverPlayer.getZ(),
					40,
					0.5,
					0.75,
					0.5,
					0.35
			);

			stack.consume(1, serverPlayer);

			serverPlayer.sendSystemMessage(Component.translatable("message.piratetoken.shop_access_activated")
					.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		}

		return InteractionResult.SUCCESS;
	}
}
