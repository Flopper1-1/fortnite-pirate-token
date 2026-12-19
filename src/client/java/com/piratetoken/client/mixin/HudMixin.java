package com.piratetoken.client.mixin;

import com.piratetoken.client.GoldenHotbarHudState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
	@Inject(method = "extractItemHotbar", at = @At("TAIL"))
	private void piratetoken$renderGoldenHotbarOutline(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		int tier = GoldenHotbarHudState.getHotbarTier();
		if (tier <= 0) {
			return;
		}

		float t = (System.nanoTime() / 1_000_000_000.0F);
		int x = graphics.guiWidth() / 2 - 91;
		int y = graphics.guiHeight() - 22;
		int w = 182;
		int h = 22;

		// Outer glow & crisp golden border
		float pulse = 0.85F + 0.15F * Mth.sin(t * (tier >= 2 ? 7.0F : 3.5F));
		int outerGold = tier == 3 ? withAlpha(0xFF8C00, 0.78F * pulse) : withAlpha(0xFFB703, (tier == 2 ? 0.85F : 0.65F) * pulse);
		int innerGold = tier == 2 ? withAlpha(0xFFF3A8, 0.96F) : withAlpha(0xFFD700, 0.92F);

		// Outer 1px aura
		drawBorder(graphics, x - 2, y - 2, w + 4, h + 4, outerGold);
		// Primary 1px bright gold border
		drawBorder(graphics, x - 1, y - 1, w + 2, h + 2, innerGold);

		// Tier 2 (Day 6) & Tier 3 (Day 7): Sweeping shiny highlight + animated sparkles
		if (tier >= 2) {
			int shimmerX = x + (int) (((t * 110.0F) % (w + 40)) - 20);
			int sStart = Math.max(x - 1, shimmerX - 10);
			int sEnd = Math.min(x + w + 1, shimmerX + 10);
			if (sEnd > sStart) {
				graphics.fill(sStart, y - 1, sEnd, y, withAlpha(0xFFFFFF, 0.95F));
				graphics.fill(sStart, y + h, sEnd, y + h + 1, withAlpha(0xFFFFFF, 0.95F));
			}

			// Animated golden sparkles along the hotbar perimeter
			int sparkleCount = tier == 3 ? 16 : 12;
			for (int i = 0; i < sparkleCount; i++) {
				float phase = (t * 2.2F + i * 0.73F);
				float twinkle = Mth.abs(Mth.sin(phase * 3.1F));
				if (twinkle < 0.35F) {
					continue;
				}
				int sx = x - 1 + (int) (((i * 37 + t * 22.0F) % (w + 2)));
				int sy = (i % 2 == 0) ? (y - 2 - (int) (twinkle * 2)) : (y + h + (int) (twinkle * 2));
				int sz = twinkle > 0.78F ? 2 : 1;
				int color = (i % 3 == 0) ? withAlpha(0xFFFFFF, twinkle) : withAlpha(0xFFE866, twinkle);
				graphics.fill(sx - sz, sy - sz, sx + sz, sy + sz, color);
			}
		}

		// Tier 3 (Day 7): Hotbar ON FIRE with animated rising flickering flames!
		if (tier == 3) {
			int flameColumns = 24;
			for (int i = 0; i < flameColumns; i++) {
				int fx = x + (i * w) / flameColumns + 2;
				float wave = Mth.abs(Mth.sin(t * 11.0F + i * 1.37F));
				float wave2 = Mth.abs(Mth.cos(t * 8.5F + i * 2.11F));
				int flameH = 3 + (int) ((wave * 0.65F + wave2 * 0.35F) * 8.0F);

				// Base deep orange-red flame
				graphics.fill(fx - 2, y - 1 - flameH, fx + 3, y - 1, withAlpha(0xFF4500, 0.55F));
				// Mid bright orange flame
				int midH = Math.max(2, (flameH * 2) / 3);
				graphics.fill(fx - 1, y - 1 - midH, fx + 2, y - 1, withAlpha(0xFF9E00, 0.8F));
				// Hot yellow-white core
				int coreH = Math.max(1, flameH / 3);
				graphics.fill(fx, y - 1 - coreH, fx + 1, y - 1, withAlpha(0xFFF6A0, 0.95F));
			}
		}
	}

	private static void drawBorder(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
		graphics.fill(x, y, x + w, y + 1, color);             // top
		graphics.fill(x, y + h - 1, x + w, y + h, color);     // bottom
		graphics.fill(x, y + 1, x + 1, y + h - 1, color);     // left
		graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, color); // right
	}

	private static int withAlpha(int rgb, float alpha) {
		int a = Math.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}
}
