package com.piratetoken.mixin;

import com.piratetoken.chest.PirateTokenChestHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContainerEntity.class)
public interface ContainerEntityMixin {
	@Shadow
	Level level();

	@Inject(
			method = "unpackChestVehicleLootTable",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/storage/loot/LootTable;fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V",
					shift = At.Shift.AFTER
			)
	)
	private void piratetoken$onUnpackChestVehicleLootTable(Player player, CallbackInfo ci) {
		if ((Object) this instanceof Container container && this.level() instanceof ServerLevel serverLevel) {
			PirateTokenChestHandler.onLootChestUnpacked(container, serverLevel, player);
		}
	}
}
