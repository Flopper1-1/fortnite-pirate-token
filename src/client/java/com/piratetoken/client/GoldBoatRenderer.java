package com.piratetoken.client;

import com.piratetoken.PirateTokenMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;

public class GoldBoatRenderer extends AbstractBoatRenderer {
	private final EntityModel<BoatRenderState> model;

	public GoldBoatRenderer(EntityRendererProvider.Context context) {
		super(context, PirateTokenMod.id("textures/entity/boat/gold.png"));
		this.model = new BoatModel(context.bakeLayer(ModelLayers.OAK_BOAT));
	}

	@Override
	protected EntityModel<BoatRenderState> model() {
		return this.model;
	}
}
