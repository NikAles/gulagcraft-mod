package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.block.BillboardBlockEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public class BillboardBlockEntityRenderer implements BlockEntityRenderer<BillboardBlockEntity> {
	private static final Identifier TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/contract_billboard.png");

	public BillboardBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public boolean rendersOutsideBoundingBox(BillboardBlockEntity blockEntity) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return 256;
	}

	@Override
	public void render(BillboardBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
		matrices.push();
		float prevFogEnd = RenderSystem.getShaderFogEnd();
		RenderSystem.setShaderFogEnd(320.0f);

		VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		MatrixStack.Entry entry = matrices.peek();
		Matrix4f mat = entry.getPositionMatrix();
		int fullLight = LightmapTextureManager.MAX_LIGHT_COORDINATE;

		// Огромный светящийся билборд 20x12 блоков, видимый сквозь туман с обеих сторон
		float minX = -9.5f;
		float maxX = 10.5f;
		float minY = -4.5f;
		float maxY = 7.5f;

		// Лицевая сторона
		float zFront = 0.58f;
		vc.vertex(mat, minX, maxY, zFront).color(255, 255, 255, 255).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);
		vc.vertex(mat, minX, minY, zFront).color(255, 255, 255, 255).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);
		vc.vertex(mat, maxX, minY, zFront).color(255, 255, 255, 255).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);
		vc.vertex(mat, maxX, maxY, zFront).color(255, 255, 255, 255).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);

		// Обратная сторона
		float zBack = -0.58f;
		vc.vertex(mat, maxX, maxY, zBack).color(255, 255, 255, 255).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, -1f);
		vc.vertex(mat, maxX, minY, zBack).color(255, 255, 255, 255).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, -1f);
		vc.vertex(mat, minX, minY, zBack).color(255, 255, 255, 255).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, -1f);
		vc.vertex(mat, minX, maxY, zBack).color(255, 255, 255, 255).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, -1f);

		RenderSystem.setShaderFogEnd(prevFogEnd);
		matrices.pop();
	}
}
