package com.piratetoken.chest;

import com.piratetoken.data.GoldenDayState;
import com.piratetoken.data.PirateTokenSavedData;
import com.piratetoken.network.GoldenDaySyncPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages:
 * 1. In-world Fortnite jackpot effects (GOLD for Pirate Token / Gold Outfit, BLUE for Gold Boat / Pickaxe / Disc / Painting).
 * 2. Syncing the active Golden Day hotbar tier to all connected clients.
 */
public final class PirateJackpotEffectManager {
	public enum Theme {
		GOLD(
				new DustParticleOptions(0xFFD700, 2.5F),
				new DustParticleOptions(0xFFF3A8, 1.9F),
				new DustParticleOptions(0xFF9F1C, 2.2F)
		),
		BLUE(
				new DustParticleOptions(0x2EA8FF, 2.5F),
				new DustParticleOptions(0x9CE5FF, 1.9F),
				new DustParticleOptions(0x0055FF, 2.2F)
		);

		final DustParticleOptions coreDust;
		final DustParticleOptions brightDust;
		final DustParticleOptions accentDust;

		Theme(DustParticleOptions coreDust, DustParticleOptions brightDust, DustParticleOptions accentDust) {
			this.coreDust = coreDust;
			this.brightDust = brightDust;
			this.accentDust = accentDust;
		}
	}

	private static final int BUILDUP_END_TICK = 28;
	private static final int TOTAL_DURATION_TICKS = 140;

	private static final List<ActiveJackpot> ACTIVE_JACKPOTS = new ArrayList<>();
	private static int lastSyncedHotbarTier = -1;
	private static int syncTickCounter = 0;

	private PirateJackpotEffectManager() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(PirateJackpotEffectManager::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			PirateTokenSavedData data = PirateTokenSavedData.get(server);
			GoldenDayState state = data.getCurrentGoldenDayState(server.overworld().getOverworldClockTime() / 24000L);
			ServerPlayNetworking.send(handler.getPlayer(), new GoldenDaySyncPayload(state.hotbarTier()));
		});
	}

	public static void startJackpot(ServerLevel level, Vec3 origin, Theme theme) {
		ACTIVE_JACKPOTS.add(new ActiveJackpot(level, origin, theme));
	}

	public static void syncGoldenDayToAll(MinecraftServer server) {
		PirateTokenSavedData data = PirateTokenSavedData.get(server);
		GoldenDayState state = data.getCurrentGoldenDayState(server.overworld().getOverworldClockTime() / 24000L);
		int tier = state.hotbarTier();
		lastSyncedHotbarTier = tier;
		GoldenDaySyncPayload payload = new GoldenDaySyncPayload(tier);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	private static void tick(MinecraftServer server) {
		syncTickCounter++;
		if (syncTickCounter >= 20) {
			syncTickCounter = 0;
			PirateTokenSavedData data = PirateTokenSavedData.get(server);
			int currentTier = data.getCurrentGoldenDayState(server.overworld().getOverworldClockTime() / 24000L).hotbarTier();
			if (currentTier != lastSyncedHotbarTier) {
				syncGoldenDayToAll(server);
			}
		}

		if (ACTIVE_JACKPOTS.isEmpty()) {
			return;
		}

		Iterator<ActiveJackpot> iterator = ACTIVE_JACKPOTS.iterator();
		while (iterator.hasNext()) {
			ActiveJackpot jackpot = iterator.next();
			jackpot.tick();
			if (jackpot.age >= TOTAL_DURATION_TICKS) {
				iterator.remove();
			}
		}
	}

	private static final class ActiveJackpot {
		private final ServerLevel level;
		private final Vec3 origin;
		private final Theme theme;
		private int age = 0;

		private ActiveJackpot(ServerLevel level, Vec3 origin, Theme theme) {
			this.level = level;
			this.origin = origin;
			this.theme = theme;
		}

		private void tick() {
			double x = this.origin.x;
			double y = this.origin.y;
			double z = this.origin.z;

			if (this.age < BUILDUP_END_TICK) {
				float progress = this.age / (float) BUILDUP_END_TICK;
				double radius = 1.6 * (1.0 - progress * 0.55);
				double angle = this.age * 0.65;
				double riseY = y + 0.4 + progress * 2.2;

				for (int arm = 0; arm < 3; arm++) {
					double a = angle + arm * (Math.PI * 2.0 / 3.0);
					double px = x + Math.cos(a) * radius;
					double pz = z + Math.sin(a) * radius;
					this.level.sendParticles(this.theme.coreDust, px, riseY, pz, 2, 0.04, 0.04, 0.04, 0.0);
					this.level.sendParticles(ParticleTypes.END_ROD, px, riseY, pz, 1, 0.02, 0.02, 0.02, 0.01);
				}

				if (this.age % 5 == 0) {
					float pitch = 0.65F + progress * 1.15F;
					this.level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 1.0F, pitch);
				}
			} else if (this.age == BUILDUP_END_TICK) {
				this.level.playSound(null, x, y, z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.MASTER, 1.3F, 1.15F);
				this.level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.MASTER, 1.4F, 1.0F);
				this.level.playSound(null, x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 1.1F, 1.1F);

				if (this.theme == Theme.GOLD) {
					this.level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1.0, z, 90, 0.7, 1.2, 0.7, 0.55);
				} else {
					this.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 1.0, z, 75, 0.7, 1.2, 0.7, 0.25);
				}
				this.level.sendParticles(ParticleTypes.FIREWORK, x, y + 1.2, z, 60, 0.5, 1.0, 0.5, 0.4);
				this.level.sendParticles(this.theme.coreDust, x, y + 1.0, z, 50, 1.0, 1.0, 1.0, 0.1);
				spawnSkyBeam(x, y, z, 36);
			} else {
				if (this.age % 2 == 0) {
					int beamHeight = this.age > 115 ? Math.max(8, 36 - (this.age - 115) * 2) : 36;
					spawnSkyBeam(x, y, z, beamHeight);
				}

				double ringY = y + ((this.age - BUILDUP_END_TICK) * 0.75) % 28.0;
				for (int i = 0; i < 8; i++) {
					double a = i * (Math.PI / 4.0) + this.age * 0.15;
					this.level.sendParticles(this.theme.brightDust, x + Math.cos(a) * 1.1, ringY, z + Math.sin(a) * 1.1, 1, 0, 0, 0, 0);
				}

				if (this.age == 38) {
					spawnFireworkBurst(x + 1.8, y + 7.5, z - 1.2);
				} else if (this.age == 56) {
					spawnFireworkBurst(x - 2.0, y + 11.0, z + 1.6);
				} else if (this.age == 76) {
					spawnFireworkBurst(x + 0.5, y + 14.5, z + 2.0);
				} else if (this.age == 98) {
					spawnFireworkBurst(x - 1.4, y + 10.5, z - 1.8);
				}
			}

			this.age++;
		}

		private void spawnSkyBeam(double x, double y, double z, int height) {
			for (int dy = 0; dy <= height; dy += 2) {
				double py = y + 0.6 + dy;
				this.level.sendParticles(this.theme.coreDust, x, py, z, 3, 0.22, 0.35, 0.22, 0.0);
				if (dy % 4 == 0) {
					this.level.sendParticles(ParticleTypes.END_ROD, x, py, z, 1, 0.18, 0.2, 0.18, 0.01);
				}
			}
		}

		private void spawnFireworkBurst(double fx, double fy, double fz) {
			this.level.playSound(null, fx, fy, fz, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.MASTER, 1.3F, 1.05F);
			this.level.playSound(null, fx, fy, fz, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.MASTER, 1.1F, 1.1F);

			this.level.sendParticles(ParticleTypes.FIREWORK, fx, fy, fz, 45, 0.4, 0.4, 0.4, 0.38);
			if (this.theme == Theme.GOLD) {
				this.level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, fx, fy, fz, 35, 0.5, 0.5, 0.5, 0.45);
			} else {
				this.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, fx, fy, fz, 35, 0.5, 0.5, 0.5, 0.2);
			}
			this.level.sendParticles(this.theme.coreDust, fx, fy, fz, 30, 1.5, 1.5, 1.5, 0.05);
			this.level.sendParticles(this.theme.accentDust, fx, fy, fz, 20, 1.8, 1.8, 1.8, 0.05);
		}
	}
}
