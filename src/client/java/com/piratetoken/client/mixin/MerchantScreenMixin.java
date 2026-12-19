package com.piratetoken.client.mixin;

import com.piratetoken.effect.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
	protected MerchantScreenMixin(MerchantMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Inject(method = "extractLabels", at = @At("TAIL"))
	private void piratetoken$renderFreeTradesBanner(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.minecraft != null && ModEffects.hasPirateShopAccess(this.minecraft.player)) {
			Component freeLabel = Component.translatable("gui.piratetoken.free_trades")
					.withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
			graphics.text(this.font, freeLabel, 108, 22, 0xFF55FF55, true);
		}
	}
}
