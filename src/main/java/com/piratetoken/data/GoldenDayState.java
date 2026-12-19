package com.piratetoken.data;

import java.util.Arrays;
import java.util.Optional;

public enum GoldenDayState {
	NORMAL("none", "Normal Day", 0),
	GOLDEN_DAY("golden_day", "Golden Day (7-Day Boost)", 1),
	GOLDEN_WEEK("golden_week", "Golden Week (Days 1-5)", 1),
	GOLDEN_WEEK_DAY_6("day6", "Golden Week — Day 6", 2),
	GOLDEN_WEEK_DAY_7("day7", "Golden Week — Day 7 (Finale)", 3);

	private final String id;
	private final String displayName;
	private final int hotbarTier; // 0 = none, 1 = gold outline, 2 = shiny + sparkles, 3 = fire + sparkles

	GoldenDayState(String id, String displayName, int hotbarTier) {
		this.id = id;
		this.displayName = displayName;
		this.hotbarTier = hotbarTier;
	}

	public String id() {
		return this.id;
	}

	public String displayName() {
		return this.displayName;
	}

	public int hotbarTier() {
		return this.hotbarTier;
	}

	public boolean isGoldenActive() {
		return this.hotbarTier > 0;
	}

	public static Optional<GoldenDayState> byId(String id) {
		if (id == null || id.isEmpty()) {
			return Optional.empty();
		}
		return Arrays.stream(values())
				.filter(state -> state.id.equalsIgnoreCase(id))
				.findFirst();
	}

	/**
	 * Determines the automatic Golden Day / Golden Week state for a given 0-based Minecraft world day.
	 * - Every 24 days (Day 24..30, 48..54, ...), a 7-day Golden Week activates (Days 1-5, Day 6, Day 7).
	 * - Otherwise, every 7th day (Day 7, 14, 21, 35, ...) is a Golden Day.
	 */
	public static GoldenDayState fromWorldDay(long worldDay) {
		long dayNumber = Math.max(1L, worldDay + 1L);

		if (dayNumber >= 24L) {
			long offset = (dayNumber - 24L) % 24L;
			if (offset < 5L) {
				return GOLDEN_WEEK;
			}
			if (offset == 5L) {
				return GOLDEN_WEEK_DAY_6;
			}
			if (offset == 6L) {
				return GOLDEN_WEEK_DAY_7;
			}
		}

		if (dayNumber % 7L == 0L) {
			return GOLDEN_DAY;
		}

		return NORMAL;
	}

	/**
	 * Computes the effective 1-in-N denominator for a given reward during this Golden Day state.
	 */
	public int applyOdds(RewardType reward, int baseDenominator) {
		int base = Math.max(1, baseDenominator);
		return switch (this) {
			case NORMAL -> base;
			case GOLDEN_DAY -> switch (reward) {
				case GOLD_OUTFIT -> Math.max(1, (int) Math.round(base / 7.5));
				case PIRATE_TOKEN -> Math.max(1, (int) Math.round(base / 1.5));
				case GOLD_BOAT -> Math.max(1, (int) Math.round(base / 10.0));
				case GOLD_PICKAXE, MUSIC_DISC, PAINTING -> Math.min(base, 62);
				case GIZMO -> base;
			};
			case GOLDEN_WEEK -> switch (reward) {
				case GOLD_OUTFIT -> Math.max(1, (int) Math.round(base / 2.0));
				case PIRATE_TOKEN, GOLD_BOAT, GIZMO -> base;
				case GOLD_PICKAXE, MUSIC_DISC, PAINTING -> Math.min(base, 21);
			};
			case GOLDEN_WEEK_DAY_6 -> switch (reward) {
				case GOLD_OUTFIT -> Math.max(1, (int) Math.round(base / 15.0));
				case PIRATE_TOKEN -> Math.max(1, (int) Math.round(base / 1.5));
				case GOLD_BOAT -> Math.max(1, (int) Math.round(base / 10.0));
				case GOLD_PICKAXE, MUSIC_DISC, PAINTING -> Math.min(base, 21);
				case GIZMO -> base;
			};
			case GOLDEN_WEEK_DAY_7 -> switch (reward) {
				case GOLD_OUTFIT -> Math.max(1, (int) Math.round(base / 30.0));
				case PIRATE_TOKEN -> Math.max(1, (int) Math.round(base / 10.0));
				case GOLD_BOAT -> Math.max(1, (int) Math.round(base / 10.0));
				case GOLD_PICKAXE, MUSIC_DISC, PAINTING -> Math.min(base, 21);
				case GIZMO -> base;
			};
		};
	}
}
