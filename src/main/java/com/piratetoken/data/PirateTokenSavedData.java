package com.piratetoken.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.piratetoken.PirateTokenMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

public class PirateTokenSavedData extends SavedData {
	public static final int DEFAULT_ODDS_DENOMINATOR = RewardType.PIRATE_TOKEN.defaultDenominator();

	public static final Codec<PirateTokenSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("custom_odds", Map.of())
					.forGetter(PirateTokenSavedData::encodeCustomOdds),
			Codec.STRING.optionalFieldOf("golden_day_override", "")
					.forGetter(data -> data.goldenDayOverride.map(GoldenDayState::id).orElse(""))
	).apply(instance, PirateTokenSavedData::new));

	public static final SavedDataType<PirateTokenSavedData> TYPE = new SavedDataType<>(
			PirateTokenMod.id("pirate_token_odds"),
			PirateTokenSavedData::new,
			CODEC,
			null
	);

	private final EnumMap<RewardType, Integer> baseOdds = new EnumMap<>(RewardType.class);
	private Optional<GoldenDayState> goldenDayOverride = Optional.empty();

	public PirateTokenSavedData() {
		for (RewardType type : RewardType.values()) {
			this.baseOdds.put(type, type.defaultDenominator());
		}
	}

	public PirateTokenSavedData(int pirateTokenOdds) {
		this();
		this.baseOdds.put(RewardType.PIRATE_TOKEN, Math.max(1, pirateTokenOdds));
	}

	private PirateTokenSavedData(Map<String, Integer> encodedOdds, String encodedOverride) {
		this();
		for (Map.Entry<String, Integer> entry : encodedOdds.entrySet()) {
			RewardType.byId(entry.getKey()).ifPresent(type ->
					this.baseOdds.put(type, Math.max(1, entry.getValue()))
			);
		}
		this.goldenDayOverride = GoldenDayState.byId(encodedOverride);
	}

	private Map<String, Integer> encodeCustomOdds() {
		Map<String, Integer> map = new HashMap<>();
		for (RewardType type : RewardType.values()) {
			int value = getBaseOdds(type);
			if (value != type.defaultDenominator()) {
				map.put(type.id(), value);
			}
		}
		return map;
	}

	public static PirateTokenSavedData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	// ---- Backwards-compatible Pirate Token odds methods ----

	public int getOddsDenominator() {
		return getBaseOdds(RewardType.PIRATE_TOKEN);
	}

	public void setOddsDenominator(int oddsDenominator) {
		setBaseOdds(RewardType.PIRATE_TOKEN, oddsDenominator);
	}

	public void resetToDefault() {
		resetBaseOdds(RewardType.PIRATE_TOKEN);
	}

	public boolean isDefault() {
		return isDefault(RewardType.PIRATE_TOKEN);
	}

	public boolean rollPirateTokenSpawn() {
		return rollReward(RewardType.PIRATE_TOKEN, GoldenDayState.NORMAL, ThreadLocalRandom.current());
	}

	public boolean rollPirateTokenSpawn(RandomGenerator random) {
		return rollReward(RewardType.PIRATE_TOKEN, GoldenDayState.NORMAL, random);
	}

	// ---- Per-reward odds methods ----

	public int getBaseOdds(RewardType type) {
		return this.baseOdds.getOrDefault(type, type.defaultDenominator());
	}

	public int getEffectiveOdds(RewardType type, GoldenDayState state) {
		return state.applyOdds(type, getBaseOdds(type));
	}

	public void setBaseOdds(RewardType type, int denominator) {
		if (denominator < 1) {
			throw new IllegalArgumentException("Odds denominator must be at least 1");
		}
		if (getBaseOdds(type) != denominator) {
			this.baseOdds.put(type, denominator);
			this.setDirty();
		}
	}

	public void resetBaseOdds(RewardType type) {
		setBaseOdds(type, type.defaultDenominator());
	}

	public void resetAllOdds() {
		for (RewardType type : RewardType.values()) {
			resetBaseOdds(type);
		}
	}

	public boolean isDefault(RewardType type) {
		return getBaseOdds(type) == type.defaultDenominator();
	}

	/**
	 * Performs an independent 1-in-N roll unaffected by player luck, enchantments, or loot context.
	 */
	public boolean rollReward(RewardType type, GoldenDayState state, RandomGenerator random) {
		int effective = getEffectiveOdds(type, state);
		return random.nextInt(effective) == 0;
	}

	// ---- Golden Day / Golden Week state ----

	public GoldenDayState getCurrentGoldenDayState(long worldDay) {
		return this.goldenDayOverride.orElseGet(() -> GoldenDayState.fromWorldDay(worldDay));
	}

	public Optional<GoldenDayState> getGoldenDayOverride() {
		return this.goldenDayOverride;
	}

	public void setGoldenDayOverride(Optional<GoldenDayState> override) {
		if (!this.goldenDayOverride.equals(override)) {
			this.goldenDayOverride = override;
			this.setDirty();
		}
	}
}
