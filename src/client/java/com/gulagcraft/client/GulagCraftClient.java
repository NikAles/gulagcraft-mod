package com.gulagcraft.client;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.client.gui.LeafletBookScreen;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.entity.ShtefanovEntity;
import com.gulagcraft.network.OpenLeafletPayload;
import com.gulagcraft.util.LeafletTexts;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class GulagCraftClient implements ClientModInitializer {
	private static final Identifier SHTEFANOV_TEXTURE = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/shtefanov.png");
	private static boolean lookingAtStalin = false;
	private static boolean wasLookingAtStalin = false;

	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BARBED_WIRE, RenderLayer.getCutout());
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

		ClientPlayNetworking.registerGlobalReceiver(OpenLeafletPayload.ID, (payload, context) -> {
			int idx = payload.textIndex();
			String text = LeafletTexts.get(idx);
			context.client().execute(() ->
					context.client().setScreen(new LeafletBookScreen(idx, text))
			);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) {
				lookingAtStalin = false;
				wasLookingAtStalin = false;
				return;
			}

			float skyAngle = client.world.getSkyAngle(1.0F);
			double sunRad = skyAngle * Math.PI * 2.0;
			Vec3d sunDir = new Vec3d(-Math.sin(sunRad), Math.cos(sunRad), 0.0).normalize();

			if (sunDir.y > -0.05) {
				Vec3d look = client.player.getRotationVec(1.0F).normalize();
				lookingAtStalin = look.dotProduct(sunDir) > 0.85;
				if (lookingAtStalin) {
					client.inGameHud.setOverlayMessage(Text.literal("§4§lСталин следит за вами..."), false);
					if (!wasLookingAtStalin) {
						client.player.playSound(SoundEvents.AMBIENT_CAVE.value(), 0.7f, 0.6f);
					}
				}
			} else {
				lookingAtStalin = false;
			}
			wasLookingAtStalin = lookingAtStalin;
		});

		HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client.player == null) return;
			int w = drawContext.getScaledWindowWidth();
			int h = drawContext.getScaledWindowHeight();

			// Страшный серый фильтр при поедании Советского мороженого
			if (client.player.hasStatusEffect(StatusEffects.DARKNESS)) {
				drawContext.fill(0, 0, w, h, 0x80101014);
				drawContext.drawCenteredTextWithShadow(
						client.textRenderer,
						Text.literal("§7§lН О С Т А Л Ь Г И Я . . ."),
						w / 2,
						h / 4,
						0xD0D0D0
				);
			}

			// Надпись перед лицом при взгляде на солнце-Сталина
			if (lookingAtStalin) {
				drawContext.fill(0, 0, w, h, 0x35450000);
				drawContext.drawCenteredTextWithShadow(
						client.textRenderer,
						Text.literal("§4§lСТАЛИН СЛЕДИТ ЗА ВАМИ..."),
						w / 2,
						h / 2 - 36,
						0xFF2222
				);
			}
		});
	}
}
