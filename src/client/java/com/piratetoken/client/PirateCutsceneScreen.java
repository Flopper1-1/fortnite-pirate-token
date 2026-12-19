package com.piratetoken.client;

import com.piratetoken.item.ModItems;
import com.piratetoken.network.PirateCutscenePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

/**
 * Full-screen Fortnite Treasure Hunters jackpot reveal cutscene.
 * Supports:
 * - "pirate_token": Gold theme, Pirate Token emblem
 * - "gold_outfit": Gold theme, Enchanted Gold Chestplate emblem
 * - "gold_boat": Blue theme, Gold Boat emblem
 */
public class PirateCutsceneScreen extends Screen {
	private static final float BUILDUP_SECONDS = 1.4F;
	private static final float DURATION_SECONDS = 6.8F;
	private static final float FADE_IN_SECONDS = 0.35F;
	private static final float FADE_OUT_SECONDS = 0.85F;

	private final String finderName;
	private final String variant;
	private final boolean blueTheme;
	private final ItemStack centerStack;
	private final ItemStack sideBadgeStack;
	private final long startNanos;
	private int ticksElapsed = 0;

	public PirateCutsceneScreen(String finderName, String variant) {
		super(Component.translatable("screen.piratetoken.cutscene.title"));
		this.finderName = finderName;
		this.variant = variant;
		this.blueTheme = PirateCutscenePayload.VARIANT_GOLD_BOAT.equals(variant);
		this.centerStack = buildCenterStack(variant);
		this.sideBadgeStack = buildSideBadgeStack(variant);
		this.startNanos = System.nanoTime();
	}

	private static ItemStack buildCenterStack(String variant) {
		if (PirateCutscenePayload.VARIANT_GOLD_OUTFIT.equals(variant)) {
			ItemStack chestplate = new ItemStack(Items.GOLDEN_CHESTPLATE);
			chestplate.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
			return chestplate;
		}
		if (PirateCutscenePayload.VARIANT_GOLD_BOAT.equals(variant)) {
			return new ItemStack(ModItems.GOLD_BOAT);
		}
		return new ItemStack(ModItems.PIRATE_TOKEN);
	}

	private static ItemStack buildSideBadgeStack(String variant) {
		if (PirateCutscenePayload.VARIANT_GOLD_OUTFIT.equals(variant)) {
			ItemStack helmet = new ItemStack(Items.GOLDEN_HELMET);
			helmet.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
			return helmet;
		}
		if (PirateCutscenePayload.VARIANT_GOLD_BOAT.equals(variant)) {
			return new ItemStack(ModItems.GOLD_BOAT);
		}
		return new ItemStack(ModItems.PIRATE_SHOP_ACCESS);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return getElapsedSeconds() >= 3.2F;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.minecraft == null) {
			return;
		}

		if (this.ticksElapsed == 0) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.BEACON_POWER_SELECT), 0.7F, 0.85F));
		} else if (this.ticksElapsed == 8) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.0F, 0.9F));
		} else if (this.ticksElapsed == 16) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.35F, 0.95F));
		} else if (this.ticksElapsed == 23) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.75F, 1.0F));
		} else if (this.ticksElapsed == 28) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.BEACON_ACTIVATE), 1.2F, 0.9F));
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST), 1.0F, 0.95F));
		} else if (this.ticksElapsed == 40) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.PLAYER_LEVELUP), 0.9F, 0.95F));
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.FIREWORK_ROCKET_TWINKLE), 1.15F, 0.8F));
		} else if (this.ticksElapsed == 56) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.BELL_RESONATE), 1.25F, 0.75F));
		}

		this.ticksElapsed++;

		if (getElapsedSeconds() >= DURATION_SECONDS) {
			this.onClose();
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		float t = getElapsedSeconds();
		if (t >= DURATION_SECONDS) {
			return;
		}

		float alpha = computeMasterAlpha(t);
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		int shakeX = 0;
		int shakeY = 0;
		if (t >= 0.75F && t < BUILDUP_SECONDS) {
			float intensity = ((t - 0.75F) / (BUILDUP_SECONDS - 0.75F)) * 3.5F;
			shakeX = (int) (Mth.sin(t * 95.0F) * intensity);
			shakeY = (int) (Mth.cos(t * 82.0F) * intensity);
		} else if (t >= BUILDUP_SECONDS && t < BUILDUP_SECONDS + 0.35F) {
			float decay = 1.0F - ((t - BUILDUP_SECONDS) / 0.35F);
			shakeX = (int) (Mth.sin(t * 110.0F) * 6.0F * decay);
			shakeY = (int) (Mth.cos(t * 97.0F) * 6.0F * decay);
		}

		int cx = centerX + shakeX;
		int cy = centerY + shakeY;

		float revealBlend = Math.clamp((t - BUILDUP_SECONDS) / 0.4F, 0.0F, 1.0F);
		int topBg, bottomBg;
		if (this.blueTheme) {
			topBg = revealBlend < 0.5F ? withAlpha(0x050B16, alpha * 0.84F) : withAlpha(0x071A38, alpha * 0.88F);
			bottomBg = revealBlend < 0.5F ? withAlpha(0x0A1F3E, alpha * 0.90F) : withAlpha(0x0B386B, alpha * 0.92F);
		} else {
			topBg = revealBlend < 0.5F ? withAlpha(0x0D0A06, alpha * 0.82F) : withAlpha(0x1E1305, alpha * 0.86F);
			bottomBg = revealBlend < 0.5F ? withAlpha(0x221604, alpha * 0.88F) : withAlpha(0x3B2406, alpha * 0.92F);
		}
		graphics.fillGradient(0, 0, this.width, this.height, topBg, bottomBg);

		if (t < BUILDUP_SECONDS) {
			drawBuildupSequence(graphics, cx, cy, t, alpha);
		} else {
			float revealTime = t - BUILDUP_SECONDS;
			drawSkyPillar(graphics, cx, revealTime, alpha);
			drawSunburstRays(graphics, cx, cy - 20, revealTime, alpha);
			drawFireworkBursts(graphics, cx, cy - 16, revealTime, alpha);
			drawSparkles(graphics, cx, cy - 20, revealTime, alpha);
			drawCenterAndBanners(graphics, cx, cy, revealTime, alpha);

			if (revealTime < 0.65F) {
				float flashProgress = 1.0F - (revealTime / 0.65F);
				int flashRgb = this.blueTheme ? 0x9EE8FF : 0xFFF08A;
				graphics.fill(0, 0, this.width, this.height, withAlpha(flashRgb, flashProgress * flashProgress * 0.92F));
			}
		}

		float barProgress = Math.clamp(t / 0.4F, 0.0F, 1.0F);
		if (t > DURATION_SECONDS - FADE_OUT_SECONDS) {
			barProgress = Math.clamp((DURATION_SECONDS - t) / FADE_OUT_SECONDS, 0.0F, 1.0F);
		}
		int barHeight = Math.max(22, (int) (this.height * 0.11F * easeOutCubic(barProgress)));
		int barColor = withAlpha(0x06060A, 0.96F);
		int trimColor = withAlpha(this.blueTheme ? 0x38BDF8 : 0xFFD23F, alpha * 0.95F);
		graphics.fill(0, 0, this.width, barHeight, barColor);
		graphics.fill(0, barHeight, this.width, barHeight + 2, trimColor);
		graphics.fill(0, this.height - barHeight, this.width, this.height, barColor);
		graphics.fill(0, this.height - barHeight - 2, this.width, this.height - barHeight, trimColor);
	}

	private void drawBuildupSequence(GuiGraphicsExtractor graphics, int cx, int cy, float t, float alpha) {
		float progress = Math.clamp(t / BUILDUP_SECONDS, 0.0F, 1.0F);
		int outerRgb = this.blueTheme ? 0x0EA5E9 : 0xFFB703;
		int coreRgb = this.blueTheme ? 0xBAE6FD : 0xFFF6B0;

		int beamHalfW = (int) (3 + progress * progress * 34);
		graphics.fill(cx - beamHalfW, 0, cx + beamHalfW, this.height, withAlpha(outerRgb, alpha * (0.18F + progress * 0.45F)));
		int coreHalfW = Math.max(1, beamHalfW / 3);
		graphics.fill(cx - coreHalfW, 0, cx + coreHalfW, this.height, withAlpha(coreRgb, alpha * (0.35F + progress * 0.55F)));

		for (int i = 0; i < 20; i++) {
			float angle = (float) (i * (Math.PI * 2.0 / 20)) + t * 2.4F;
			float dist = (1.0F - progress) * 150.0F + 10.0F;
			int px = cx + (int) (Mth.cos(angle) * dist);
			int py = cy + (int) (Mth.sin(angle) * dist * 0.7F);
			int size = 2 + (int) (progress * 3);
			graphics.fill(px - size, py - size, px + size, py + size, withAlpha(coreRgb, alpha * (0.4F + progress * 0.6F)));
		}

		int glowR = (int) (14 + progress * 48);
		graphics.fill(cx - glowR, cy - glowR, cx + glowR, cy + glowR, withAlpha(outerRgb, alpha * progress * 0.35F));
	}

	private void drawSkyPillar(GuiGraphicsExtractor graphics, int cx, float revealTime, float alpha) {
		float pulse = 1.0F + 0.08F * Mth.sin(revealTime * 7.0F);
		int outerW = (int) (72 * pulse);
		int midW = (int) (38 * pulse);
		int coreW = (int) (14 * pulse);

		int outerRgb = this.blueTheme ? 0x0284C7 : 0xFF9F1C;
		int midRgb = this.blueTheme ? 0x38BDF8 : 0xFFD700;
		int coreRgb = this.blueTheme ? 0xE0F2FE : 0xFFF8C6;

		graphics.fill(cx - outerW, 0, cx + outerW, this.height, withAlpha(outerRgb, alpha * 0.16F));
		graphics.fill(cx - midW, 0, cx + midW, this.height, withAlpha(midRgb, alpha * 0.25F));
		graphics.fill(cx - coreW, 0, cx + coreW, this.height, withAlpha(coreRgb, alpha * 0.34F));
	}

	private void drawFireworkBursts(GuiGraphicsExtractor graphics, int cx, int cy, float revealTime, float alpha) {
		int c1 = this.blueTheme ? 0x38BDF8 : 0xFFD700;
		int c2 = this.blueTheme ? 0xBAE6FD : 0xFFF07C;
		int c3 = this.blueTheme ? 0x0EA5E9 : 0xFFB703;
		int c4 = this.blueTheme ? 0x7DD3FC : 0xFFE566;

		drawSingleFirework(graphics, cx - 120, cy - 35, revealTime - 0.15F, alpha, c1);
		drawSingleFirework(graphics, cx + 125, cy - 28, revealTime - 0.55F, alpha, c2);
		drawSingleFirework(graphics, cx - 95, cy + 25, revealTime - 1.10F, alpha, c3);
		drawSingleFirework(graphics, cx + 105, cy + 18, revealTime - 1.55F, alpha, c4);
	}

	private void drawSingleFirework(GuiGraphicsExtractor graphics, int fx, int fy, float age, float alpha, int color) {
		if (age < 0.0F || age > 1.35F) {
			return;
		}
		float p = age / 1.35F;
		float fade = (1.0F - p) * (1.0F - p) * alpha;
		float radius = easeOutCubic(p) * 68.0F;
		int rays = 14;
		for (int i = 0; i < rays; i++) {
			float angle = (float) (i * (Math.PI * 2.0 / rays));
			int sx = fx + (int) (Mth.cos(angle) * radius);
			int sy = fy + (int) (Mth.sin(angle) * radius + p * p * 18.0F);
			int sz = p < 0.5F ? 3 : 2;
			graphics.fill(sx - sz, sy - sz, sx + sz, sy + sz, withAlpha(color, fade));
		}
	}

	private void drawCenterAndBanners(GuiGraphicsExtractor graphics, int cx, int cy, float revealTime, float alpha) {
		float tokenReveal = Math.clamp(revealTime / 0.55F, 0.0F, 1.0F);
		float easedScale = easeOutBack(tokenReveal);
		float pulse = 1.0F + 0.05F * Mth.sin(revealTime * 5.2F);
		float itemScale = 5.4F * easedScale * pulse;
		float bobY = Mth.sin(revealTime * 3.0F) * 4.5F;

		if (itemScale > 0.05F && !this.centerStack.isEmpty()) {
			int haloR = (int) (54 * easedScale * pulse);
			graphics.fill(
					cx - haloR,
					(int) (cy - 24 + bobY) - haloR,
					cx + haloR,
					(int) (cy - 24 + bobY) + haloR,
					withAlpha(this.blueTheme ? 0x38BDF8 : 0xFFD700, alpha * 0.22F)
			);

			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(cx, cy - 24 + bobY);
			pose.rotate(Mth.sin(revealTime * 2.2F) * 0.09F);
			pose.scale(itemScale, itemScale);
			graphics.item(this.centerStack, -8, -8);
			pose.popMatrix();
		}

		// Select variant-specific text (audio sequence is identical for every reward cutscene)
		String tagKey, headlineKey, finderKey, rewardKey;
		if (PirateCutscenePayload.VARIANT_GOLD_OUTFIT.equals(this.variant)) {
			tagKey = "screen.piratetoken.cutscene.gold_outfit.tag";
			headlineKey = "screen.piratetoken.cutscene.gold_outfit.headline";
			finderKey = "screen.piratetoken.cutscene.gold_outfit.finder";
			rewardKey = "screen.piratetoken.cutscene.gold_outfit.reward";
		} else if (PirateCutscenePayload.VARIANT_GOLD_BOAT.equals(this.variant)) {
			tagKey = "screen.piratetoken.cutscene.gold_boat.tag";
			headlineKey = "screen.piratetoken.cutscene.gold_boat.headline";
			finderKey = "screen.piratetoken.cutscene.gold_boat.finder";
			rewardKey = "screen.piratetoken.cutscene.gold_boat.reward";
		} else {
			tagKey = "screen.piratetoken.cutscene.mythic_tag";
			headlineKey = "screen.piratetoken.cutscene.headline";
			finderKey = "screen.piratetoken.cutscene.finder";
			rewardKey = "screen.piratetoken.cutscene.reward";
		}

		ChatFormatting primaryFmt = this.blueTheme ? ChatFormatting.AQUA : ChatFormatting.GOLD;
		int primaryRgb = this.blueTheme ? 0x67E8F9 : 0xFFD94A;
		int tagRgb = this.blueTheme ? 0xBAE6FD : 0xFFE866;

		float tagAlpha = alpha * Math.clamp((revealTime - 0.1F) / 0.35F, 0.0F, 1.0F);
		if (tagAlpha > 0.02F) {
			Component mythicTag = Component.translatable(tagKey).withStyle(primaryFmt, ChatFormatting.BOLD);
			graphics.centeredText(this.font, mythicTag, cx, cy - 86, withAlpha(tagRgb, tagAlpha));
		}

		float titleAlpha = alpha * Math.clamp((revealTime - 0.15F) / 0.4F, 0.0F, 1.0F);
		if (titleAlpha > 0.02F) {
			Component mainTitle = Component.translatable(headlineKey).withStyle(primaryFmt, ChatFormatting.BOLD);
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(cx, cy + 32);
			float titleScale = 1.85F * easeOutBack(Math.clamp((revealTime - 0.15F) / 0.45F, 0.0F, 1.0F));
			pose.scale(titleScale, titleScale);
			graphics.centeredText(this.font, mainTitle, 0, 0, withAlpha(primaryRgb, titleAlpha));
			pose.popMatrix();
		}

		float subAlpha = alpha * Math.clamp((revealTime - 0.55F) / 0.45F, 0.0F, 1.0F);
		if (subAlpha > 0.02F) {
			Component finderText = Component.translatable(finderKey, this.finderName).withStyle(ChatFormatting.WHITE);
			Component rewardText = Component.translatable(rewardKey).withStyle(primaryFmt, ChatFormatting.BOLD);

			graphics.centeredText(this.font, finderText, cx, cy + 56, withAlpha(0xF8FAFC, subAlpha));
			graphics.centeredText(this.font, rewardText, cx, cy + 72, withAlpha(tagRgb, subAlpha));

			if (!this.sideBadgeStack.isEmpty()) {
				int textHalfWidth = this.font.width(rewardText) / 2;
				graphics.item(this.sideBadgeStack, cx - textHalfWidth - 24, cy + 67);
				graphics.item(this.sideBadgeStack, cx + textHalfWidth + 8, cy + 67);
			}
		}
	}

	private void drawSunburstRays(GuiGraphicsExtractor graphics, int cx, int cy, float t, float alpha) {
		int rayCount = 14;
		float baseAngle = t * 0.42F;
		int rayLength = Math.max(this.width, this.height) / 2 + 60;
		int rayColor = withAlpha(this.blueTheme ? 0x38BDF8 : 0xFFD23F, alpha * 0.16F);

		Matrix3x2fStack pose = graphics.pose();
		for (int i = 0; i < rayCount; i++) {
			float angle = baseAngle + (float) (i * (Math.PI * 2.0 / rayCount));
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(angle);
			graphics.fill(-7, -rayLength, 7, 0, rayColor);
			pose.popMatrix();
		}
	}

	private void drawSparkles(GuiGraphicsExtractor graphics, int cx, int cy, float t, float alpha) {
		int sparkleCount = 28;
		int cA = this.blueTheme ? 0xE0F2FE : 0xFFF2A6;
		int cB = this.blueTheme ? 0x38BDF8 : 0xFFB703;
		for (int i = 0; i < sparkleCount; i++) {
			float angle = (float) (i * (Math.PI * 2.0 / sparkleCount)) + t * (0.55F + (i % 3) * 0.25F);
			float radius = 62.0F + (i % 4) * 32.0F + Mth.sin(t * 3.2F + i) * 14.0F;
			int sx = cx + (int) (Mth.cos(angle) * radius);
			int sy = cy + (int) (Mth.sin(angle) * radius * 0.65F);
			float twinkle = 0.4F + 0.6F * Mth.abs(Mth.sin(t * 6.0F + i * 1.3F));
			int size = (i % 3 == 0) ? 3 : 2;
			int color = (i % 2 == 0) ? withAlpha(cA, alpha * twinkle) : withAlpha(cB, alpha * twinkle);
			graphics.fill(sx - size, sy - size, sx + size, sy + size, color);
		}
	}

	private float getElapsedSeconds() {
		return (System.nanoTime() - this.startNanos) / 1_000_000_000.0F;
	}

	private static float computeMasterAlpha(float t) {
		if (t < FADE_IN_SECONDS) {
			return Math.clamp(t / FADE_IN_SECONDS, 0.0F, 1.0F);
		}
		if (t > DURATION_SECONDS - FADE_OUT_SECONDS) {
			return Math.clamp((DURATION_SECONDS - t) / FADE_OUT_SECONDS, 0.0F, 1.0F);
		}
		return 1.0F;
	}

	private static float easeOutCubic(float x) {
		float inv = 1.0F - Math.clamp(x, 0.0F, 1.0F);
		return 1.0F - inv * inv * inv;
	}

	private static float easeOutBack(float x) {
		float clamped = Math.clamp(x, 0.0F, 1.0F);
		float c1 = 1.70158F;
		float c3 = c1 + 1.0F;
		float xm1 = clamped - 1.0F;
		return 1.0F + c3 * xm1 * xm1 * xm1 + c1 * xm1 * xm1;
	}

	private static int withAlpha(int rgb, float alpha) {
		int a = Math.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}
}
