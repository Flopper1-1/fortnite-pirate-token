package com.piratetoken.data;

import java.util.Arrays;
import java.util.Optional;

public enum RewardType {
	GOLD_OUTFIT("gold_outfit", "Gold Outfit", 1_562_500),
	PIRATE_TOKEN("pirate_token", "Fortnite Pirate Token", 137_500),
	GOLD_BOAT("gold_boat", "Gold Boat", 7_813),
	GOLD_PICKAXE("gold_pickaxe", "Gold Pickaxe", 568),
	MUSIC_DISC("music_disc", "Special Music Disc", 391),
	PAINTING("painting", "Special Painting", 272),
	GIZMO("gizmo", "Gizmo", 127);

	private final String id;
	private final String displayName;
	private final int defaultDenominator;

	RewardType(String id, String displayName, int defaultDenominator) {
		this.id = id;
		this.displayName = displayName;
		this.defaultDenominator = defaultDenominator;
	}

	public String id() {
		return this.id;
	}

	public String displayName() {
		return this.displayName;
	}

	public int defaultDenominator() {
		return this.defaultDenominator;
	}

	public static Optional<RewardType> byId(String id) {
		return Arrays.stream(values())
				.filter(type -> type.id.equalsIgnoreCase(id))
				.findFirst();
	}
}
