package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.entity.BomberEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class BomberRenderer extends EntityRenderer<BomberEntity> {
	private static final Identifier TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/bomber_plane.png");

	public BomberRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
	}

	@Override
	public Identifier getTexture(BomberEntity entity) {
		return TEXTURE;
	}

	@Override
	public void render(BomberEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();
		var vel = entity.getVelocity();
		float angle = (float) Math.toDegrees(Math.atan2(vel.x, vel.z));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));

		VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));

		// Фюзеляж (длинный корпус)
		drawBox(matrices, vc, light, -1.2f, 0f, -6.5f, 1.2f, 2.2f, 6.5f, 200, 200, 200);
		// Нос и кабина
		drawBox(matrices, vc, light, -0.9f, 0.2f, 6.5f, 0.9f, 1.8f, 8.2f, 160, 180, 200);
		// Крылья (размах 18 блоков!)
		drawBox(matrices, vc, light, -9.0f, 1.1f, -1.8f, 9.0f, 1.5f, 2.4f, 185, 190, 180);
		// Хвостовой стабилизатор и киль
		drawBox(matrices, vc, light, -3.2f, 1.4f, -6.4f, 3.2f, 1.7f, -4.8f, 185, 190, 180);
		drawBox(matrices, vc, light, -0.25f, 1.7f, -6.5f, 0.25f, 4.2f, -4.5f, 170, 50, 50);

		// 4 пропеллерных мотора на крыльях
		for (float mx : new float[]{-5.5f, -2.8f, 2.8f, 5.5f}) {
			drawBox(matrices, vc, light, mx - 0.5f, 0.6f, 0.2f, mx + 0.5f, 1.6f, 3.2f, 120, 120, 120);
			// Вращающийся винт
			matrices.push();
			matrices.translate(mx, 1.1f, 3.3f);
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((entity.age + tickDelta) * 55f));
			drawBox(matrices, vc, light, -1.1f, -0.15f, -0.1f, 1.1f, 0.15f, 0.1f, 40, 40, 40);
			matrices.pop();
		}

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	private static void drawBox(MatrixStack matrices, VertexConsumer vc, int light,
								float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
		MatrixStack.Entry e = matrices.peek();
		Matrix4f m = e.getPositionMatrix();
		// Top & bottom
		quad(vc, m, e, light, r, g, b, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, 0, 1, 0);
		quad(vc, m, e, light, r-25, g-25, b-25, x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2, 0, -1, 0);
		// Sides
		quad(vc, m, e, light, r-10, g-10, b-10, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, 0, 0, 1);
		quad(vc, m, e, light, r-15, g-15, b-15, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, 0, 0, -1);
		quad(vc, m, e, light, r-20, g-20, b-20, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, -1, 0, 0);
		quad(vc, m, e, light, r-5, g-5, b-5, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, 1, 0, 0);
	}

	private static void quad(VertexConsumer vc, Matrix4f m, MatrixStack.Entry e, int light, int r, int g, int b,
							 float x1, float y1, float z1, float x2, float y2, float z2,
							 float x3, float y3, float z3, float x4, float y4, float z4, float nx, float ny, float nz) {
		int cr = Math.max(0, Math.min(255, r));
		int cg = Math.max(0, Math.min(255, g));
		int cb = Math.max(0, Math.min(255, b));
		vc.vertex(m, x1, y1, z1).color(cr, cg, cb, 255).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, nx, ny, nz);
		vc.vertex(m, x2, y2, z2).color(cr, cg, cb, 255).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, nx, ny, nz);
		vc.vertex(m, x3, y3, z3).color(cr, cg, cb, 255).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, nx, ny, nz);
		vc.vertex(m, x4, y4, z4).color(cr, cg, cb, 255).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, nx, ny, nz);
	}
}
