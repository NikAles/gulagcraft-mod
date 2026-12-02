package com.gulagcraft.client;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.entity.ShtefanovEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class GulagCraftClient implements ClientModInitializer {
	private static final Identifier SHTEFANOV_TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/shtefanov.png");

	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.SHTEFANOV, context ->
				new BipedEntityRenderer<ShtefanovEntity, BipedEntityModel<ShtefanovEntity>>(
						context,
						new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)),
						0.5f
				) {
					@Override
					public Identifier getTexture(ShtefanovEntity entity) {
						return SHTEFANOV_TEXTURE;
					}
				}
		);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) return;

			// Вычисляем направление на солнце (Сталина)
			float skyAngle = client.world.getSkyAngle(1.0F);
			double sunRad = skyAngle * Math.PI * 2.0;
			Vec3d sunDir = new Vec3d(-Math.sin(sunRad), Math.cos(sunRad), 0.0).normalize();

			if (sunDir.y > 0.05) {
				Vec3d look = client.player.getRotationVec(1.0F).normalize();
				if (look.dotProduct(sunDir) > 0.96) {
					client.inGameHud.setOverlayMessage(Text.literal("§4§lСталин следит за вами..."), false);
				}
			}
		});
	}
}
