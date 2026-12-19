package com.piratetoken.chest;

import com.piratetoken.PirateTokenMod;
import com.piratetoken.effect.ModEffects;
import com.piratetoken.item.ModItems;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public final class PirateRewardFactory {
	private static final Identifier END_CITY_ADVANCEMENT = Identifier.withDefaultNamespace("end/find_end_city");

	private record PaintingEntry(String id, String displayName) {
	}

	private static final List<PaintingEntry> SPECIAL_PAINTINGS = List.of(
			new PaintingEntry("plunder_in_paradise", "Plunder in Paradise"),
			new PaintingEntry("so_kawaii", "So Kawaii"),
			new PaintingEntry("may_fortune_find_you", "May Fortune Find You"),
			new PaintingEntry("oscars_wraps", "Oscar's Wraps"),
			new PaintingEntry("jones_and_the_straw_hats", "Jones and the Straw Hats")
	);

	private PirateRewardFactory() {
	}

	/**
	 * Creates a full Gold Outfit armor set: Helmet, Chestplate, Leggings, Boots
	 * enchanted with Protection X, Unbreaking X, and Mending.
	 */
	public static List<ItemStack> createGoldOutfit(HolderLookup.Provider registries) {
		HolderLookup.RegistryLookup<Enchantment> enchants = registries.lookupOrThrow(Registries.ENCHANTMENT);
		Holder<Enchantment> protection = enchants.getOrThrow(Enchantments.PROTECTION);
		Holder<Enchantment> unbreaking = enchants.getOrThrow(Enchantments.UNBREAKING);
		Holder<Enchantment> mending = enchants.getOrThrow(Enchantments.MENDING);

		List<Item> pieces = List.of(
				Items.GOLDEN_HELMET,
				Items.GOLDEN_CHESTPLATE,
				Items.GOLDEN_LEGGINGS,
				Items.GOLDEN_BOOTS
		);

		return pieces.stream().map(piece -> {
			ItemStack stack = new ItemStack(piece);
			stack.enchant(protection, 10);
			stack.enchant(unbreaking, 10);
			stack.enchant(mending, 1);
			return stack;
		}).toList();
	}

	public static ItemStack createGoldBoat() {
		return new ItemStack(ModItems.GOLD_BOAT);
	}

	/**
	 * Creates a Gold Pickaxe with Unbreaking V, Mending, Efficiency V, and Looting III.
	 */
	public static ItemStack createGoldPickaxe(HolderLookup.Provider registries) {
		HolderLookup.RegistryLookup<Enchantment> enchants = registries.lookupOrThrow(Registries.ENCHANTMENT);
		ItemStack stack = new ItemStack(Items.GOLDEN_PICKAXE);
		stack.enchant(enchants.getOrThrow(Enchantments.UNBREAKING), 5);
		stack.enchant(enchants.getOrThrow(Enchantments.MENDING), 1);
		stack.enchant(enchants.getOrThrow(Enchantments.EFFICIENCY), 5);
		stack.enchant(enchants.getOrThrow(Enchantments.LOOTING), 3);
		return stack;
	}

	public static ItemStack createRandomMusicDisc(RandomGenerator random) {
		List<Item> discs = ModItems.ALL_MUSIC_DISCS;
		return new ItemStack(discs.get(random.nextInt(discs.size())));
	}

	public static ItemStack createRandomPainting(HolderLookup.Provider registries, RandomGenerator random) {
		PaintingEntry entry = SPECIAL_PAINTINGS.get(random.nextInt(SPECIAL_PAINTINGS.size()));
		ItemStack stack = new ItemStack(Items.PAINTING);

		ResourceKey<PaintingVariant> key = ResourceKey.create(Registries.PAINTING_VARIANT, PirateTokenMod.id(entry.id()));
		registries.lookup(Registries.PAINTING_VARIANT)
				.flatMap(lookup -> lookup.get(key))
				.ifPresent(holder -> stack.set(DataComponents.PAINTING_VARIANT, holder));

		stack.set(DataComponents.CUSTOM_NAME, Component.literal(entry.displayName()).withStyle(ChatFormatting.GOLD));
		return stack;
	}

	/**
	 * Creates 1 of the 5 Gizmos:
	 * 0: Ender Chest (requires "The City at the End of the Game" advancement, else Black Bundle)
	 * 1: Speed Potion (3 minutes)
	 * 2: Night Vision Potion (3 minutes)
	 * 3: Super Night Vision Potion (1 min entity Glowing aura + 3 min Night Vision)
	 * 4: Working Yellow Firework
	 */
	public static ItemStack createRandomGizmo(ServerPlayer player, RandomGenerator random) {
		int roll = random.nextInt(5);
		return switch (roll) {
			case 0 -> createEnderChestOrBundle(player);
			case 1 -> createSpeedPotion();
			case 2 -> createNightVisionPotion();
			case 3 -> createSuperNightVisionPotion();
			default -> createYellowFirework();
		};
	}

	private static ItemStack createEnderChestOrBundle(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		if (server != null) {
			AdvancementHolder advancement = server.getAdvancements().get(END_CITY_ADVANCEMENT);
			if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
				return new ItemStack(Items.ENDER_CHEST);
			}
		}
		return new ItemStack(Items.DYED_BUNDLE.black());
	}

	public static ItemStack createSpeedPotion() {
		ItemStack stack = new ItemStack(Items.POTION);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
				Optional.empty(),
				Optional.of(0x7CAFC6),
				List.of(new MobEffectInstance(MobEffects.SPEED, 3 * 60 * 20, 0)),
				Optional.empty()
		));
		stack.set(DataComponents.CUSTOM_NAME, Component.literal("Speed Potion (3:00)").withStyle(ChatFormatting.AQUA));
		return stack;
	}

	public static ItemStack createNightVisionPotion() {
		ItemStack stack = new ItemStack(Items.POTION);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
				Optional.empty(),
				Optional.of(0x1F1FA1),
				List.of(new MobEffectInstance(MobEffects.NIGHT_VISION, 3 * 60 * 20, 0)),
				Optional.empty()
		));
		stack.set(DataComponents.CUSTOM_NAME, Component.literal("Night Vision Potion (3:00)").withStyle(ChatFormatting.BLUE));
		return stack;
	}

	public static ItemStack createSuperNightVisionPotion() {
		ItemStack stack = new ItemStack(Items.POTION);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
				Optional.empty(),
				Optional.of(0x55FFFF),
				List.of(
						new MobEffectInstance(ModEffects.SUPER_NIGHT_VISION, 60 * 20, 0),
						new MobEffectInstance(MobEffects.NIGHT_VISION, 3 * 60 * 20, 0)
				),
				Optional.empty()
		));
		stack.set(DataComponents.CUSTOM_NAME, Component.literal("Super Night Vision Potion").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		return stack;
	}

	public static ItemStack createYellowFirework() {
		ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
		FireworkExplosion explosion = new FireworkExplosion(
				FireworkExplosion.Shape.LARGE_BALL,
				IntList.of(0xFFEA00, 0xFFD700),
				IntList.of(0xFFF6A0, 0xFFFFFF),
				true,
				true
		);
		stack.set(DataComponents.FIREWORKS, new Fireworks(2, List.of(explosion)));
		stack.set(DataComponents.CUSTOM_NAME, Component.literal("Yellow Firework").withStyle(ChatFormatting.YELLOW));
		return stack;
	}
}
