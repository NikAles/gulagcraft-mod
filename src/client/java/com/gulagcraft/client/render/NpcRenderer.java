package com.gulagcraft.client.render;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

public class NpcRenderer<T extends MobEntity> extends MobEntityRenderer<T, BipedEntityModel<T>> {
	private final Identifier texture;

	public NpcRenderer(EntityRendererFactory.Context ctx, Identifier texture, EntityModelLayer layer) {
		super(ctx, new BipedEntityModel<>(ctx.getPart(layer)), 0.5f);
		this.texture = texture;
		this.addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
	}

	@Override
	public Identifier getTexture(T entity) {
		return this.texture;
	}
}
