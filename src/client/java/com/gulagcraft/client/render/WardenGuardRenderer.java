package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.entity.WardenGuardEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WardenGuardRenderer extends MobEntityRenderer<WardenGuardEntity, PlayerEntityModel<WardenGuardEntity>> {
	private static final Identifier TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/warden_guard.png");

	public WardenGuardRenderer(EntityRendererFactory.Context ctx) {
		super(ctx, new PlayerEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER), false), 1.3f);
		this.addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
	}

	@Override
	public Identifier getTexture(WardenGuardEntity entity) {
		return TEXTURE;
	}

	@Override
	protected void scale(WardenGuardEntity entity, MatrixStack matrices, float amount) {
		// Рост ~5 блоков в высоту вместе с объёмной фуражкой и огромной дубинкой в руке
		matrices.scale(2.65f, 2.65f, 2.65f);
	}
}
