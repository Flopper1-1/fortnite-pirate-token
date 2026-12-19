package com.piratetoken.sound;

import com.piratetoken.PirateTokenMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;

public final class ModSounds {
	public static final SoundEvent MUSIC_DISC_NO_TRESPASSING = registerSound("music_disc.no_trespassing");
	public static final SoundEvent MUSIC_DISC_LONDON = registerSound("music_disc.london");
	public static final SoundEvent MUSIC_DISC_PPPP = registerSound("music_disc.pppp");
	public static final SoundEvent MUSIC_DISC_WELLERMAN = registerSound("music_disc.wellerman");
	public static final SoundEvent MUSIC_DISC_I_FOLLOW_RIVERS = registerSound("music_disc.i_follow_rivers");

	public static final ResourceKey<JukeboxSong> SONG_NO_TRESPASSING = songKey("no_trespassing");
	public static final ResourceKey<JukeboxSong> SONG_LONDON = songKey("london");
	public static final ResourceKey<JukeboxSong> SONG_PPPP = songKey("pppp");
	public static final ResourceKey<JukeboxSong> SONG_WELLERMAN = songKey("wellerman");
	public static final ResourceKey<JukeboxSong> SONG_I_FOLLOW_RIVERS = songKey("i_follow_rivers");

	private ModSounds() {
	}

	private static SoundEvent registerSound(String name) {
		Identifier id = PirateTokenMod.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	private static ResourceKey<JukeboxSong> songKey(String name) {
		return ResourceKey.create(Registries.JUKEBOX_SONG, PirateTokenMod.id(name));
	}

	public static void register() {
		// Triggers static initialization.
	}
}
