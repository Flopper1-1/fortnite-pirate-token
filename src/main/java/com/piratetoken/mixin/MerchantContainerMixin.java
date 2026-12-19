package com.piratetoken.mixin;

import com.piratetoken.effect.ModEffects;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantContainer.class)
public abstract class MerchantContainerMixin {
	@Shadow
	@Final
	private Merchant merchant;

	@Shadow
	private MerchantOffer activeOffer;

	@Shadow
	private int selectionHint;

	@Shadow
	private int futureXp;

	@Shadow
	public abstract void setItem(int slot, ItemStack stack);

	@Shadow
	public abstract ItemStack getItem(int slot);

	@Inject(method = "updateSellItem", at = @At("HEAD"), cancellable = true)
	private void piratetoken$freeTradesUpdateSellItem(CallbackInfo ci) {
		if (!ModEffects.hasPirateShopAccess(this.merchant.getTradingPlayer())) {
			return;
		}

		this.activeOffer = null;
		MerchantOffers offers = this.merchant.getOffers();
		if (offers.isEmpty()) {
			this.setItem(2, ItemStack.EMPTY);
			this.futureXp = 0;
		} else {
			int index = Math.clamp(this.selectionHint, 0, offers.size() - 1);
			MerchantOffer offer = offers.get(index);
			this.activeOffer = offer;
			if (offer.isOutOfStock()) {
				this.setItem(2, ItemStack.EMPTY);
				this.futureXp = 0;
			} else {
				this.setItem(2, offer.assemble());
				this.futureXp = offer.getXp();
			}
		}

		this.merchant.notifyTradeUpdated(this.getItem(2));
		ci.cancel();
	}
}
