package com.piratetoken;

import com.piratetoken.chest.PirateTokenChestHandler;
import com.piratetoken.data.GoldenDayState;
import com.piratetoken.data.PirateTokenSavedData;
import com.piratetoken.data.RewardType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PirateTokenSavedDataTest {
	@Test
	void defaultOddsMatchSpecification() {
		PirateTokenSavedData data = new PirateTokenSavedData();
		assertEquals(1_562_500, data.getBaseOdds(RewardType.GOLD_OUTFIT));
		assertEquals(137_500, data.getBaseOdds(RewardType.PIRATE_TOKEN));
		assertEquals(7_813, data.getBaseOdds(RewardType.GOLD_BOAT));
		assertEquals(568, data.getBaseOdds(RewardType.GOLD_PICKAXE));
		assertEquals(391, data.getBaseOdds(RewardType.MUSIC_DISC));
		assertEquals(272, data.getBaseOdds(RewardType.PAINTING));
		assertEquals(127, data.getBaseOdds(RewardType.GIZMO));
		assertTrue(data.isDefault());
		assertFalse(data.isDirty());
	}

	@Test
	void setAndResetOddsWorkAndTrackDirtyState() {
		PirateTokenSavedData data = new PirateTokenSavedData();
		data.setBaseOdds(RewardType.GOLD_BOAT, 25);
		assertEquals(25, data.getBaseOdds(RewardType.GOLD_BOAT));
		assertFalse(data.isDefault(RewardType.GOLD_BOAT));
		assertTrue(data.isDirty());

		data.setDirty(false);
		data.resetAllOdds();
		assertEquals(7_813, data.getBaseOdds(RewardType.GOLD_BOAT));
		assertTrue(data.isDefault(RewardType.GOLD_BOAT));
		assertTrue(data.isDirty());
	}

	@Test
	void rejectsNonPositiveOddsDenominator() {
		PirateTokenSavedData data = new PirateTokenSavedData();
		assertThrows(IllegalArgumentException.class, () -> data.setOddsDenominator(0));
		assertThrows(IllegalArgumentException.class, () -> data.setOddsDenominator(-10));
	}

	@Test
	void goldenDayCalendarAndMultipliersMatchSpecification() {
		assertEquals(GoldenDayState.GOLDEN_DAY, GoldenDayState.fromWorldDay(6));
		assertEquals(208_333, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.GOLD_OUTFIT, 1_562_500));
		assertEquals(91_667, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.PIRATE_TOKEN, 137_500));
		assertEquals(781, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.GOLD_BOAT, 7_813));
		assertEquals(62, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.GOLD_PICKAXE, 568));
		assertEquals(62, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.MUSIC_DISC, 391));
		assertEquals(62, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.PAINTING, 272));
		assertEquals(127, GoldenDayState.GOLDEN_DAY.applyOdds(RewardType.GIZMO, 127));

		assertEquals(GoldenDayState.GOLDEN_WEEK, GoldenDayState.fromWorldDay(23));
		assertEquals(781_250, GoldenDayState.GOLDEN_WEEK.applyOdds(RewardType.GOLD_OUTFIT, 1_562_500));
		assertEquals(137_500, GoldenDayState.GOLDEN_WEEK.applyOdds(RewardType.PIRATE_TOKEN, 137_500));
		assertEquals(7_813, GoldenDayState.GOLDEN_WEEK.applyOdds(RewardType.GOLD_BOAT, 7_813));
		assertEquals(21, GoldenDayState.GOLDEN_WEEK.applyOdds(RewardType.PAINTING, 272));
		assertEquals(127, GoldenDayState.GOLDEN_WEEK.applyOdds(RewardType.GIZMO, 127));

		assertEquals(GoldenDayState.GOLDEN_WEEK_DAY_6, GoldenDayState.fromWorldDay(28));
		assertEquals(2, GoldenDayState.GOLDEN_WEEK_DAY_6.hotbarTier());
		assertEquals(104_167, GoldenDayState.GOLDEN_WEEK_DAY_6.applyOdds(RewardType.GOLD_OUTFIT, 1_562_500));
		assertEquals(91_667, GoldenDayState.GOLDEN_WEEK_DAY_6.applyOdds(RewardType.PIRATE_TOKEN, 137_500));
		assertEquals(781, GoldenDayState.GOLDEN_WEEK_DAY_6.applyOdds(RewardType.GOLD_BOAT, 7_813));
		assertEquals(21, GoldenDayState.GOLDEN_WEEK_DAY_6.applyOdds(RewardType.MUSIC_DISC, 391));

		assertEquals(GoldenDayState.GOLDEN_WEEK_DAY_7, GoldenDayState.fromWorldDay(29));
		assertEquals(3, GoldenDayState.GOLDEN_WEEK_DAY_7.hotbarTier());
		assertEquals(52_083, GoldenDayState.GOLDEN_WEEK_DAY_7.applyOdds(RewardType.GOLD_OUTFIT, 1_562_500));
		assertEquals(13_750, GoldenDayState.GOLDEN_WEEK_DAY_7.applyOdds(RewardType.PIRATE_TOKEN, 137_500));
		assertEquals(781, GoldenDayState.GOLDEN_WEEK_DAY_7.applyOdds(RewardType.GOLD_BOAT, 7_813));
		assertEquals(21, GoldenDayState.GOLDEN_WEEK_DAY_7.applyOdds(RewardType.GOLD_PICKAXE, 568));
		assertEquals(127, GoldenDayState.GOLDEN_WEEK_DAY_7.applyOdds(RewardType.GIZMO, 127));
	}

	@Test
	void grantsTwoPirateShopAccessTokens() {
		assertEquals(2, PirateTokenChestHandler.GRANTED_TOKEN_COUNT);
	}
}
