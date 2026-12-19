package com.piratetoken.item;

import com.piratetoken.entity.GoldBoatEntity;
import com.piratetoken.entity.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GoldBoatItem extends Item {
	public GoldBoatItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hitResult.getType() == HitResult.Type.MISS) {
			return InteractionResult.PASS;
		}

		Vec3 look = player.getViewVector(1.0F);
		List<Entity> entities = level.getEntities(player, player.getBoundingBox().expandTowards(look.scale(5.0)).inflate(1.0), EntitySelector.CAN_BE_PICKED);
		if (!entities.isEmpty()) {
			Vec3 eyePos = player.getEyePosition();
			for (Entity entity : entities) {
				AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
				if (box.contains(eyePos)) {
					return InteractionResult.PASS;
				}
			}
		}

		if (hitResult.getType() == HitResult.Type.BLOCK) {
			Vec3 pos = hitResult.getLocation();
			GoldBoatEntity boat = new GoldBoatEntity(ModEntities.GOLD_BOAT, level);
			boat.setInitialPos(pos.x, pos.y, pos.z);
			boat.setYRot(player.getYRot());
			if (!level.noCollision(boat, boat.getBoundingBox())) {
				return InteractionResult.FAIL;
			}
			if (level instanceof ServerLevel serverLevel) {
				serverLevel.addFreshEntity(boat);
				serverLevel.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
				stack.consume(1, player);
			}
			player.awardStat(Stats.ITEM_USED.get(this));
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}
}
