package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.entity.MilitaryVehicleEntity;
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

public class MilitaryVehicleRenderer extends EntityRenderer<MilitaryVehicleEntity> {
	private static final Identifier TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/military_vehicle.png");

	public MilitaryVehicleRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
	}

	@Override
	public Identifier getTexture(MilitaryVehicleEntity entity) {
		return TEXTURE;
	}

	@Override
	public void render(MilitaryVehicleEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();
		var vel = entity.getVelocity();
		float angle = (float) Math.toDegrees(Math.atan2(vel.x, vel.z));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));

		VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));

		if (entity.isTank()) {
			// Гусеницы
			drawBox(matrices, vc, light, -1.8f, 0f, -2.8f, -1.1f, 0.9f, 2.8f, 45, 45, 48);
			drawBox(matrices, vc, light, 1.1f, 0f, -2.8f, 1.8f, 0.9f, 2.8f, 45, 45, 48);
			// Бронекорпус
			drawBox(matrices, vc, light, -1.4f, 0.4f, -2.6f, 1.4f, 1.5f, 2.6f, 110, 125, 95);
			// Башня
			drawBox(matrices, vc, light, -0.95f, 1.5f, -1.1f, 0.95f, 2.4f, 1.1f, 120, 135, 105);
			// Дуло пушки
			drawBox(matrices, vc, light, -0.18f, 1.85f, 1.1f, 0.18f, 2.15f, 4.4f, 90, 95, 85);
		} else {
			// Военный грузовик: колёса
			for (float wz : new float[]{-2.0f, 1.8f}) {
				drawBox(matrices, vc, light, -1.6f, 0f, wz - 0.5f, -1.1f, 1.0f, wz + 0.5f, 35, 35, 38);
				drawBox(matrices, vc, light, 1.1f, 0f, wz - 0.5f, 1.6f, 1.0f, wz + 0.5f, 35, 35, 38);
			}
			// Рама и кузов с тентом
			drawBox(matrices, vc, light, -1.3f, 0.6f, -2.9f, 1.3f, 2.8f, 0.8f, 100, 115, 88);
			// Кабина
			drawBox(matrices, vc, light, -1.25f, 0.6f, 0.8f, 1.25f, 2.3f, 2.5f, 115, 130, 98);
			// Капот
			drawBox(matrices, vc, light, -1.0f, 0.6f, 2.5f, 1.0f, 1.5f, 3.5f, 115, 130, 98);
		}

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	private static void drawBox(MatrixStack matrices, VertexConsumer vc, int light,
								float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
		MatrixStack.Entry e = matrices.peek();
		Matrix4f m = e.getPositionMatrix();
		quad(vc, m, e, light, r, g, b, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, 0, 1, 0);
		quad(vc, m, e, light, r-25, g-25, b-25, x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2, 0, -1, 0);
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
