package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.entity.CosmicHandEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public class CosmicHandRenderer extends EntityRenderer<CosmicHandEntity> {
	private static final Identifier TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/cosmic_hand.png");

	public CosmicHandRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
	}

	@Override
	public Identifier getTexture(CosmicHandEntity entity) {
		return TEXTURE;
	}

	@Override
	public void render(CosmicHandEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();
		VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		MatrixStack.Entry entry = matrices.peek();
		Matrix4f mat = entry.getPositionMatrix();
		int fullLight = LightmapTextureManager.MAX_LIGHT_COORDINATE;

		// Рисуем гигантскую 6x6 блоков горизонтальную ладонь, падающую плашмя сверху
		float r = 3.0f;
		vc.vertex(mat, -r, 0.2f, -r).color(255, 255, 255, 255).texture(0f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 1f, 0f);
		vc.vertex(mat, -r, 0.2f, r).color(255, 255, 255, 255).texture(0f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 1f, 0f);
		vc.vertex(mat, r, 0.2f, r).color(255, 255, 255, 255).texture(1f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 1f, 0f);
		vc.vertex(mat, r, 0.2f, -r).color(255, 255, 255, 255).texture(1f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 1f, 0f);

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}
}
