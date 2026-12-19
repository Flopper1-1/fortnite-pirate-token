package com.piratetoken.entity;

import com.piratetoken.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.Level;

/**
 * Golden Boat:
 * - Surfs on both water and lava (fire-immune)
 * - 3x faster than a regular boat (via AbstractBoatMixin)
 * - 3x durability (takes 1/3 damage before breaking)
 * - Grants Saturation, Resistance, Regeneration, and Fire Resistance while riding
 */
public class GoldBoatEntity extends Boat {
	public GoldBoatEntity(EntityType<? extends Boat> entityType, Level level) {
		super(entityType, level, () -> ModItems.GOLD_BOAT);
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_FIRE)) {
			return false;
		}
		// 3x durability: divide incoming damage by 3
		return super.hurtServer(level, source, amount / 3.0F);
	}

	@Override
	public void tick() {
		super.tick();
		this.clearFire();

		if (!this.level().isClientSide() && this.tickCount % 10 == 0) {
			for (Entity passenger : this.getPassengers()) {
				if (passenger instanceof LivingEntity living) {
					living.clearFire();
					living.addEffect(new MobEffectInstance(MobEffects.SATURATION, 40, 0, true, false, true));
					living.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 0, true, false, true));
					living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, true, false, true));
					living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false, true));
				}
			}
		}
	}
}
