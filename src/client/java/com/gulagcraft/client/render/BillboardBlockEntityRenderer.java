package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.block.BillboardBlockEntity;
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
		return 192;
	}

	@Override
	public void render(BillboardBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
		matrices.push();
		VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		MatrixStack.Entry entry = matrices.peek();
		Matrix4f mat = entry.getPositionMatrix();
		int fullLight = LightmapTextureManager.MAX_LIGHT_COORDINATE;

		// Рисуем гигантский двусторонний билборд 16x10 блоков перед вышкой
		float minX = -7.5f;
		float maxX = 8.5f;
		float minY = -4.0f;
		float maxY = 6.0f;
		float z = 0.52f;

		vc.vertex(mat, minX, maxY, z).color(255, 255, 255, 255).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);
		vc.vertex(mat, minX, minY, z).color(255, 255, 255, 255).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);
		vc.vertex(mat, maxX, minY, z).color(255, 255, 255, 255).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);
		vc.vertex(mat, maxX, maxY, z).color(255, 255, 255, 255).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(entry, 0f, 0f, 1f);

		matrices.pop();
	}
}
