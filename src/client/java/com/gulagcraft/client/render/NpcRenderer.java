package com.gulagcraft.client.render;

import net.minecraft.client.model.ModelPart;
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
		super(ctx, createModel(ctx.getPart(layer), layer), 0.5f);
		this.texture = texture;
		this.addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
	}

	private static <T extends MobEntity> BipedEntityModel<T> createModel(ModelPart root, EntityModelLayer layer) {
		if (layer.equals(CampNpcModels.SHTEFANOV)) {
			// The photographic UVs cover 32 pixels per face. Keep the head eight model units wide.
			ModelPart portrait = root.getChild("head").getChild("face");
			portrait.xScale = 0.25f;
			portrait.yScale = 0.25f;
			portrait.zScale = 0.25f;
		}
		return new BipedEntityModel<>(root);
	}

	@Override
	public Identifier getTexture(T entity) {
		return this.texture;
	}
}
