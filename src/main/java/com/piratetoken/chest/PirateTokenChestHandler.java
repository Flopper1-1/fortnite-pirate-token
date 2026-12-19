package com.piratetoken.chest;

import com.piratetoken.data.GoldenDayState;
import com.piratetoken.data.PirateTokenSavedData;
import com.piratetoken.data.RewardType;
import com.piratetoken.item.ModItems;
import com.piratetoken.network.PirateCutscenePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

public final class PirateTokenChestHandler {
	/** Finding the Pirate Token grants 2 Pirate Shop Access tokens to every player. */
	public static final int GRANTED_TOKEN_COUNT = 2;

	private static final Map<UUID, RewardType> PENDING_CHEST_REWARD = new ConcurrentHashMap<>();

	private PirateTokenChestHandler() {
	}

	/**
	 * Called whenever a loot chest unpacks its loot table.
	 * Performs independent luck-immune rolls for all Treasure Hunters rewards using the current Golden Day state.
	 */
	public static void onLootChestUnpacked(Container container, ServerLevel level, Player opener) {
		MinecraftServer server = level.getServer();
		if (server == null || container.getContainerSize() <= 0) {
			return;
		}

		PirateTokenSavedData savedData = PirateTokenSavedData.get(server);
		GoldenDayState dayState = savedData.getCurrentGoldenDayState(server.overworld().getOverworldClockTime() / 24000L);
		RandomGenerator random = ThreadLocalRandom.current();

		// Roll rarest-to-most-common so a chest awards at most one special jackpot roll per chest.
		for (RewardType reward : RewardType.values()) {
			if (savedData.rollReward(reward, dayState, random)) {
				if (reward == RewardType.PIRATE_TOKEN) {
					insertIntoRandomSlot(container, new ItemStack(ModItems.PIRATE_TOKEN), random);
				} else if (opener instanceof ServerPlayer serverPlayer) {
					PENDING_CHEST_REWARD.put(serverPlayer.getUUID(), reward);
				} else {
					placeNonPlayerRewardInChest(container, level, reward, random);
				}
				return;
			}
		}
	}

	private static void placeNonPlayerRewardInChest(Container container, ServerLevel level, RewardType reward, RandomGenerator random) {
		switch (reward) {
			case GOLD_OUTFIT -> {
				for (ItemStack piece : PirateRewardFactory.createGoldOutfit(level.registryAccess())) {
					insertIntoRandomSlot(container, piece, random);
				}
			}
			case GOLD_BOAT -> insertIntoRandomSlot(container, PirateRewardFactory.createGoldBoat(), random);
			case GOLD_PICKAXE -> insertIntoRandomSlot(container, PirateRewardFactory.createGoldPickaxe(level.registryAccess()), random);
			case MUSIC_DISC -> insertIntoRandomSlot(container, PirateRewardFactory.createRandomMusicDisc(random), random);
			case PAINTING -> insertIntoRandomSlot(container, PirateRewardFactory.createRandomPainting(level.registryAccess(), random), random);
			case GIZMO -> insertIntoRandomSlot(container, PirateRewardFactory.createYellowFirework(), random);
			default -> {
			}
		}
	}

	public static void insertIntoRandomSlot(Container container, ItemStack stack, RandomGenerator random) {
		int size = container.getContainerSize();
		if (size <= 0) {
			return;
		}

		List<Integer> emptySlots = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			if (container.getItem(i).isEmpty()) {
				emptySlots.add(i);
			}
		}

		int targetSlot = !emptySlots.isEmpty()
				? emptySlots.get(random.nextInt(emptySlots.size()))
				: random.nextInt(size);

		container.setItem(targetSlot, stack);
		container.setChanged();
	}

	/**
	 * Called immediately after a ServerPlayer opens any ChestMenu.
	 */
	public static void handleChestOpened(ServerPlayer opener, ChestMenu chestMenu) {
		MinecraftServer server = opener.level().getServer();
		if (server == null) {
			return;
		}

		Container container = chestMenu.getContainer();
		Vec3 effectOrigin = resolveContainerOrigin(container, opener);

		// 1. Check for Fortnite Pirate Token in the chest first!
		int tokenSlot = findPirateTokenSlot(container);
		if (tokenSlot >= 0) {
			PENDING_CHEST_REWARD.remove(opener.getUUID());
			triggerPirateTokenReward(opener, server, container, tokenSlot, effectOrigin);
			return;
		}

		// 2. Check pending loot-chest roll reward (Gold Outfit, Gold Boat, Gold Pickaxe, Music Disc, Painting, Gizmo)
		RewardType pending = PENDING_CHEST_REWARD.remove(opener.getUUID());
		if (pending == null) {
			return;
		}

		RandomGenerator random = ThreadLocalRandom.current();
		switch (pending) {
			case GOLD_OUTFIT -> {
				opener.closeContainer();
				PirateJackpotEffectManager.startJackpot(opener.level(), effectOrigin, PirateJackpotEffectManager.Theme.GOLD);
				for (ItemStack armorPiece : PirateRewardFactory.createGoldOutfit(opener.level().registryAccess())) {
					giveOrDrop(opener, armorPiece);
				}
				ServerPlayNetworking.send(opener, new PirateCutscenePayload(
						opener.getName().getString(),
						PirateCutscenePayload.VARIANT_GOLD_OUTFIT
				));
				broadcastCutsceneAnnouncement(
						server,
						opener,
						Component.translatable("message.piratetoken.gold_outfit_found", opener.getName().getString())
								.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
				);
			}
			case GOLD_BOAT -> {
				opener.closeContainer();
				PirateJackpotEffectManager.startJackpot(opener.level(), effectOrigin, PirateJackpotEffectManager.Theme.BLUE);
				giveOrDrop(opener, PirateRewardFactory.createGoldBoat());
				ServerPlayNetworking.send(opener, new PirateCutscenePayload(
						opener.getName().getString(),
						PirateCutscenePayload.VARIANT_GOLD_BOAT
				));
				broadcastCutsceneAnnouncement(
						server,
						opener,
						Component.translatable("message.piratetoken.gold_boat_found", opener.getName().getString())
								.withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
				);
			}
			case GOLD_PICKAXE -> {
				PirateJackpotEffectManager.startJackpot(opener.level(), effectOrigin, PirateJackpotEffectManager.Theme.BLUE);
				giveOrDrop(opener, PirateRewardFactory.createGoldPickaxe(opener.level().registryAccess()));
				opener.sendSystemMessage(Component.translatable("message.piratetoken.gold_pickaxe_found")
						.withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
			}
			case MUSIC_DISC -> {
				PirateJackpotEffectManager.startJackpot(opener.level(), effectOrigin, PirateJackpotEffectManager.Theme.BLUE);
				ItemStack disc = PirateRewardFactory.createRandomMusicDisc(random);
				giveOrDrop(opener, disc);
				opener.sendSystemMessage(Component.translatable("message.piratetoken.music_disc_found", disc.getHoverName())
						.withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
			}
			case PAINTING -> {
				PirateJackpotEffectManager.startJackpot(opener.level(), effectOrigin, PirateJackpotEffectManager.Theme.BLUE);
				ItemStack painting = PirateRewardFactory.createRandomPainting(opener.level().registryAccess(), random);
				giveOrDrop(opener, painting);
				opener.sendSystemMessage(Component.translatable("message.piratetoken.painting_found", painting.getHoverName())
						.withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
			}
			case GIZMO -> {
				ItemStack gizmo = PirateRewardFactory.createRandomGizmo(opener, random);
				giveOrDrop(opener, gizmo);
				opener.level().playSound(
						null,
						opener.getX(),
						opener.getY(),
						opener.getZ(),
						SoundEvents.EXPERIENCE_ORB_PICKUP,
						SoundSource.PLAYERS,
						1.0F,
						1.25F
				);
			}
			default -> {
			}
		}
	}

	private static void triggerPirateTokenReward(
			ServerPlayer opener,
			MinecraftServer server,
			Container container,
			int tokenSlot,
			Vec3 effectOrigin
	) {
		ItemStack slotStack = container.getItem(tokenSlot);
		slotStack.shrink(1);
		if (slotStack.isEmpty()) {
			container.setItem(tokenSlot, ItemStack.EMPTY);
		}
		container.setChanged();

		opener.closeContainer();
		PirateJackpotEffectManager.startJackpot(opener.level(), effectOrigin, PirateJackpotEffectManager.Theme.GOLD);

		String finderName = opener.getName().getString();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			giveOrDrop(player, new ItemStack(ModItems.PIRATE_SHOP_ACCESS, GRANTED_TOKEN_COUNT));
		}

		broadcastCutsceneAnnouncement(
				server,
				opener,
				Component.translatable("message.piratetoken.server_found", finderName, GRANTED_TOKEN_COUNT)
						.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
		);

		ServerPlayNetworking.send(opener, new PirateCutscenePayload(finderName, PirateCutscenePayload.VARIANT_PIRATE_TOKEN));
	}

	private static void broadcastCutsceneAnnouncement(MinecraftServer server, ServerPlayer opener, Component message) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.sendSystemMessage(message);
			if (player != opener) {
				player.level().playSound(
						null,
						player.getX(),
						player.getY(),
						player.getZ(),
						SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
						SoundSource.MASTER,
						1.0F,
						1.0F
				);
			}
		}
	}

	private static Vec3 resolveContainerOrigin(Container container, ServerPlayer fallbackPlayer) {
		if (container instanceof BlockEntity blockEntity) {
			return Vec3.atCenterOf(blockEntity.getBlockPos());
		}
		if (container instanceof Entity entity) {
			return entity.position();
		}
		return fallbackPlayer.position();
	}

	private static int findPirateTokenSlot(Container container) {
		int size = container.getContainerSize();
		for (int i = 0; i < size; i++) {
			ItemStack stack = container.getItem(i);
			if (!stack.isEmpty() && stack.is(ModItems.PIRATE_TOKEN)) {
				return i;
			}
		}
		return -1;
	}

	public static void giveOrDrop(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			ItemEntity dropped = new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), stack);
			dropped.setNoPickUpDelay();
			player.level().addFreshEntity(dropped);
		}
	}
}
