package com.piratetoken.client;

public final class GoldenHotbarHudState {
	private static volatile int hotbarTier = 0;

	private GoldenHotbarHudState() {
	}

	public static int getHotbarTier() {
		return hotbarTier;
	}

	public static void setHotbarTier(int tier) {
		hotbarTier = Math.clamp(tier, 0, 3);
	}
}
