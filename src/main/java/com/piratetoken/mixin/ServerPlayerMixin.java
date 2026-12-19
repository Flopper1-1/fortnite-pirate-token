package com.piratetoken.mixin;

import com.piratetoken.chest.PirateTokenChestHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.OptionalInt;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	@Inject(method = "openMenu", at = @At("RETURN"))
	private void piratetoken$onOpenMenu(MenuProvider menuProvider, CallbackInfoReturnable<OptionalInt> cir) {
		if (cir.getReturnValue().isPresent()) {
			ServerPlayer self = (ServerPlayer) (Object) this;
			if (self.containerMenu instanceof ChestMenu chestMenu) {
				PirateTokenChestHandler.handleChestOpened(self, chestMenu);
			}
		}
	}
}
