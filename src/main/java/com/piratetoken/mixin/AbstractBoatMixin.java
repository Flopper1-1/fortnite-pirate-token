package com.piratetoken.mixin;

import com.piratetoken.entity.GoldBoatEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
	@Shadow
	private boolean inputUp;

	@Shadow
	private boolean inputDown;

	@Shadow
	private boolean inputLeft;

	@Shadow
	private boolean inputRight;

	@Redirect(
			method = {"getWaterLevelAbove", "checkInWater", "isUnderwater"},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"
			)
	)
	private boolean piratetoken$goldBoatSurfsLava(FluidState fluidState, TagKey<Fluid> tag) {
		if ((Object) this instanceof GoldBoatEntity && tag == FluidTags.WATER) {
			return fluidState.is(FluidTags.WATER) || fluidState.is(FluidTags.LAVA);
		}
		return fluidState.is(tag);
	}

	@Inject(method = "controlBoat", at = @At("TAIL"))
	private void piratetoken$goldBoatTripleSpeed(CallbackInfo ci) {
		if (!((Object) this instanceof GoldBoatEntity boat) || !boat.isVehicle()) {
			return;
		}

		// Vanilla controlBoat adds 0.04F (forward), -0.005F (reverse), or 0.005F (turn).
		// Adding 2x extra thrust yields 3x total thrust and 3x top speed on water and lava!
		float extraThrust = 0.0F;
		if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
			extraThrust += 0.01F;
		}
		if (this.inputUp) {
			extraThrust += 0.08F;
		}
		if (this.inputDown) {
			extraThrust -= 0.01F;
		}

		if (extraThrust != 0.0F) {
			float yawRad = boat.getYRot() * Mth.DEG_TO_RAD;
			boat.setDeltaMovement(boat.getDeltaMovement().add(
					Mth.sin(-yawRad) * extraThrust,
					0.0,
					Mth.cos(yawRad) * extraThrust
			));
		}
	}
}
