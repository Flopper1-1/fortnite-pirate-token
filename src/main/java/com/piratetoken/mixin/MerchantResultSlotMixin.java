package com.piratetoken.mixin;

import com.piratetoken.effect.ModEffects;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantResultSlot.class)
public abstract class MerchantResultSlotMixin {
	@Shadow
	@Final
	private MerchantContainer slots;

	@Shadow
	@Final
	private Merchant merchant;

	@Shadow
	protected abstract void checkTakeAchievements(ItemStack stack);

	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void piratetoken$allowFreeTradePickup(Player player, CallbackInfoReturnable<Boolean> cir) {
		if (!ModEffects.hasPirateShopAccess(player)) {
			return;
		}
		MerchantOffer activeOffer = this.slots.getActiveOffer();
		cir.setReturnValue(activeOffer != null && !activeOffer.isOutOfStock());
	}

	@Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
	private void piratetoken$completeFreeTrade(Player player, ItemStack stack, CallbackInfo ci) {
		if (!ModEffects.hasPirateShopAccess(player)) {
			return;
		}

		this.checkTakeAchievements(stack);
		MerchantOffer activeOffer = this.slots.getActiveOffer();
		if (activeOffer != null && !activeOffer.isOutOfStock()) {
			// Complete the trade without taking any payment items from slots 0 or 1.
			this.merchant.notifyTrade(activeOffer);
			player.awardStat(Stats.TRADED_WITH_VILLAGER);
			this.merchant.overrideXp(this.merchant.getVillagerXp() + activeOffer.getXp());
			this.slots.updateSellItem();
		}

		ci.cancel();
	}
}
