package com.piratetoken.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Super Night Vision: highlights all living entities within 48 blocks with Glowing for 1 minute.
 */
public class SuperNightVisionEffect extends MobEffect {
	private static final double GLOW_RADIUS = 48.0;

	public SuperNightVisionEffect() {
		super(MobEffectCategory.BENEFICIAL, 0x55FFFF);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % 10 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		AABB box = entity.getBoundingBox().inflate(GLOW_RADIUS);
		List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, box, target -> target != entity && target.isAlive());
		for (LivingEntity target : nearby) {
			target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false, false));
		}
		return true;
	}
}
