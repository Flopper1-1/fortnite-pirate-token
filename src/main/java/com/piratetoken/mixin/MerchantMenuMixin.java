package com.piratetoken.mixin;

import com.piratetoken.effect.ModEffects;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantMenu.class)
public abstract class MerchantMenuMixin extends AbstractContainerMenu {
	@Shadow
	@Final
	private Merchant trader;

	@Shadow
	@Final
	private MerchantContainer tradeContainer;

	@Shadow
	public abstract MerchantOffers getOffers();

	protected MerchantMenuMixin(MenuType<?> menuType, int containerId) {
		super(menuType, containerId);
	}

	@Inject(method = "tryMoveItems", at = @At("HEAD"), cancellable = true)
	private void piratetoken$skipPaymentMoveWhenFree(int selectedMerchantRecipe, CallbackInfo ci) {
		if (!ModEffects.hasPirateShopAccess(this.trader.getTradingPlayer())) {
			return;
		}

		if (selectedMerchantRecipe < 0 || selectedMerchantRecipe >= this.getOffers().size()) {
			ci.cancel();
			return;
		}

		// Return any items placed in the payment slots back to the player's inventory.
		ItemStack slot0 = this.tradeContainer.getItem(0);
		if (!slot0.isEmpty()) {
			if (this.moveItemStackTo(slot0, 3, 39, true)) {
				this.tradeContainer.setItem(0, slot0);
			}
		}
		ItemStack slot1 = this.tradeContainer.getItem(1);
		if (!slot1.isEmpty()) {
			if (this.moveItemStackTo(slot1, 3, 39, true)) {
				this.tradeContainer.setItem(1, slot1);
			}
		}

		this.tradeContainer.setSelectionHint(selectedMerchantRecipe);
		this.tradeContainer.updateSellItem();
		ci.cancel();
	}
}
