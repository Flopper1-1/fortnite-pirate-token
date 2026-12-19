package com.piratetoken.item;

import com.piratetoken.PirateTokenMod;
import com.piratetoken.sound.ModSounds;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;

import java.util.List;
import java.util.function.Function;

public final class ModItems {
	public static final Item PIRATE_TOKEN = registerItem(
			"pirate_token",
			FortnitePirateTokenItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
	);

	public static final Item PIRATE_SHOP_ACCESS = registerItem(
			"pirate_shop_access",
			PirateShopAccessItem::new,
			new Item.Properties()
					.stacksTo(16)
					.rarity(Rarity.EPIC)
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
	);

	public static final Item GOLD_BOAT = registerItem(
			"gold_boat",
			GoldBoatItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
	);

	public static final Item MUSIC_DISC_NO_TRESPASSING = registerMusicDisc("music_disc_no_trespassing", ModSounds.SONG_NO_TRESPASSING);
	public static final Item MUSIC_DISC_LONDON = registerMusicDisc("music_disc_london", ModSounds.SONG_LONDON);
	public static final Item MUSIC_DISC_PPPP = registerMusicDisc("music_disc_pppp", ModSounds.SONG_PPPP);
	public static final Item MUSIC_DISC_WELLERMAN = registerMusicDisc("music_disc_wellerman", ModSounds.SONG_WELLERMAN);
	public static final Item MUSIC_DISC_I_FOLLOW_RIVERS = registerMusicDisc("music_disc_i_follow_rivers", ModSounds.SONG_I_FOLLOW_RIVERS);

	public static final List<Item> ALL_MUSIC_DISCS = List.of(
			MUSIC_DISC_NO_TRESPASSING,
			MUSIC_DISC_LONDON,
			MUSIC_DISC_PPPP,
			MUSIC_DISC_WELLERMAN,
			MUSIC_DISC_I_FOLLOW_RIVERS
	);

	private ModItems() {
	}

	private static Item registerMusicDisc(String name, ResourceKey<JukeboxSong> songKey) {
		return registerItem(
				name,
				Item::new,
				new Item.Properties()
						.stacksTo(1)
						.rarity(Rarity.RARE)
						.jukeboxPlayable(songKey)
		);
	}

	private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, PirateTokenMod.id(name));
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void register() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
			entries.accept(PIRATE_TOKEN);
			entries.accept(PIRATE_SHOP_ACCESS);
			entries.accept(GOLD_BOAT);
			for (Item disc : ALL_MUSIC_DISCS) {
				entries.accept(disc);
			}
		});
	}
}
