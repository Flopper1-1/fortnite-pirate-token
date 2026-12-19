package com.piratetoken.mixin;

import com.piratetoken.chest.PirateTokenChestHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomizableContainer.class)
public interface RandomizableContainerMixin {
	@Shadow
	Level getLevel();

	@Inject(
			method = "unpackLootTable",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/storage/loot/LootTable;fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V",
					shift = At.Shift.AFTER
			)
	)
	private void piratetoken$onUnpackLootTable(Player player, CallbackInfo ci) {
		if ((Object) this instanceof ChestBlockEntity && this.getLevel() instanceof ServerLevel serverLevel) {
			PirateTokenChestHandler.onLootChestUnpacked((Container) this, serverLevel, player);
		}
	}
}
