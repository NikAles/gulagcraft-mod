package com.gulagcraft.client;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.block.ModBlockEntities;
import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.client.gui.CampShopScreen;
import com.gulagcraft.client.gui.CasinoScreen;
import com.gulagcraft.client.gui.LeafletBookScreen;
import com.gulagcraft.client.gui.ShtefanovDialogScreen;
import com.gulagcraft.client.render.BillboardBlockEntityRenderer;
import com.gulagcraft.client.render.BomberRenderer;
import com.gulagcraft.client.render.CosmicHandRenderer;
import com.gulagcraft.client.render.MilitaryVehicleRenderer;
import com.gulagcraft.client.render.NpcRenderer;
import com.gulagcraft.client.render.CampNpcModels;
import com.gulagcraft.client.render.WardenGuardRenderer;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.network.CasinoResultPayload;
import com.gulagcraft.network.OpenCasinoPayload;
import com.gulagcraft.network.OpenLeafletPayload;
import com.gulagcraft.network.OpenShopPayload;
import com.gulagcraft.network.OpenShtefanovPayload;
import com.gulagcraft.network.ShtefanovResultPayload;
import com.gulagcraft.util.GulagSchedule;
import com.gulagcraft.util.LeafletTexts;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class GulagCraftClient implements ClientModInitializer {
	private static final Identifier SHTEFANOV_TEX = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/shtefanov.png");
	private static final Identifier PRISONER_TEX = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/prisoner.png");
	private static final Identifier VENDOR_TEX = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/camp_vendor.png");

	private static boolean lookingAtStalin = false;
	private static boolean wasLookingAtStalin = false;
	private static int factorySoundTimer = 0;
	private static int droneSoundTimer = 0;
	private static int screamSoundTimer = 0;

	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BARBED_WIRE, RenderLayer.getCutout());
		BlockEntityRendererFactories.register(ModBlockEntities.BILLBOARD, BillboardBlockEntityRenderer::new);

		CampNpcModels.register();
		EntityRendererRegistry.register(ModEntities.SHTEFANOV, ctx -> new NpcRenderer<>(ctx, SHTEFANOV_TEX, CampNpcModels.SHTEFANOV));
		EntityRendererRegistry.register(ModEntities.PRISONER, ctx -> new NpcRenderer<>(ctx, PRISONER_TEX, CampNpcModels.WORKER));
		EntityRendererRegistry.register(ModEntities.CAMP_VENDOR, ctx -> new NpcRenderer<>(ctx, VENDOR_TEX, CampNpcModels.VENDOR));
		EntityRendererRegistry.register(ModEntities.WARDEN_GUARD, WardenGuardRenderer::new);
		EntityRendererRegistry.register(ModEntities.COSMIC_HAND, CosmicHandRenderer::new);
		EntityRendererRegistry.register(ModEntities.BOMBER, BomberRenderer::new);
		EntityRendererRegistry.register(ModEntities.MILITARY_VEHICLE, MilitaryVehicleRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(OpenLeafletPayload.ID, (payload, context) -> {
			int idx = payload.textIndex();
			String text = LeafletTexts.get(idx);
			context.client().execute(() -> context.client().setScreen(new LeafletBookScreen(idx, text)));
		});

		ClientPlayNetworking.registerGlobalReceiver(OpenCasinoPayload.ID, (payload, context) -> {
			context.client().execute(() -> context.client().setScreen(new CasinoScreen(payload.pos())));
		});

		ClientPlayNetworking.registerGlobalReceiver(CasinoResultPayload.ID, (payload, context) -> {
			context.client().execute(() -> {
				if (context.client().currentScreen instanceof CasinoScreen screen) {
					screen.applyServerResult(payload.s1(), payload.s2(), payload.s3(), payload.won(), payload.message());
				}
			});
		});

		ClientPlayNetworking.registerGlobalReceiver(OpenShopPayload.ID, (payload, context) -> {
			int bal = payload.laborDays();
			context.client().execute(() -> {
				if (context.client().currentScreen instanceof CampShopScreen shop) {
					shop.updateBalance(bal);
				} else {
					context.client().setScreen(new CampShopScreen(bal));
				}
			});
		});

		ClientPlayNetworking.registerGlobalReceiver(OpenShtefanovPayload.ID, (payload, context) -> {
			int st = payload.questStage();
			context.client().execute(() -> context.client().setScreen(new ShtefanovDialogScreen(st)));
		});

		ClientPlayNetworking.registerGlobalReceiver(ShtefanovResultPayload.ID, (payload, context) -> {
			int st = payload.questStage();
			String msg = payload.message();
			context.client().execute(() -> {
				if (context.client().currentScreen instanceof ShtefanovDialogScreen dlg) {
					dlg.updateQuestResult(st, msg);
				}
			});
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) {
				lookingAtStalin = false;
				wasLookingAtStalin = false;
				return;
			}
			if (client.isPaused()) return;

			var rand = client.world.random;

			// 1. Пепел летит с неба вокруг игрока
			for (int i = 0; i < 6; i++) {
				double px = client.player.getX() + (rand.nextDouble() - 0.5) * 32.0;
				double pz = client.player.getZ() + (rand.nextDouble() - 0.5) * 32.0;
				double py = client.player.getY() + 2.0 + rand.nextDouble() * 14.0;
				client.world.addParticle(ParticleTypes.ASH, px, py, pz, 0.025, -0.05, 0.015);
			}
			for (int i = 0; i < 3; i++) {
				double px = client.player.getX() + (rand.nextDouble() - 0.5) * 28.0;
				double pz = client.player.getZ() + (rand.nextDouble() - 0.5) * 28.0;
				double py = client.player.getY() + 3.0 + rand.nextDouble() * 12.0;
				client.world.addParticle(ParticleTypes.WHITE_ASH, px, py, pz, 0.02, -0.04, 0.01);
			}

			// 2. Громкие страшные крики при поедании Советского мороженого
			if (client.player.hasStatusEffect(StatusEffects.DARKNESS)) {
				screamSoundTimer++;
				if (screamSoundTimer >= 42) {
					screamSoundTimer = 0;
					client.player.playSound(SoundEvents.ENTITY_GHAST_SCREAM, 2.5f, 0.35f + rand.nextFloat() * 0.15f);
					client.player.playSound(SoundEvents.ENTITY_ENDERMAN_SCREAM, 2.0f, 0.30f + rand.nextFloat() * 0.15f);
				}
			} else {
				screamSoundTimer = 40;
			}

			// 3. Тяжёлые металлические звуки и звуки работающего завода вдалеке
			factorySoundTimer++;
			if (factorySoundTimer >= 220 + rand.nextInt(160)) {
				factorySoundTimer = 0;
				double angle = rand.nextDouble() * Math.PI * 2.0;
				double dist = 14.0 + rand.nextDouble() * 12.0;
				double sx = client.player.getX() + Math.cos(angle) * dist;
				double sz = client.player.getZ() + Math.sin(angle) * dist;
				double sy = client.player.getY() + (rand.nextDouble() - 0.5) * 6.0;

				int pick = rand.nextInt(5);
				SoundEvent sound;
				float pitch;
				switch (pick) {
					case 0 -> { sound = SoundEvents.BLOCK_ANVIL_LAND; pitch = 0.25f + rand.nextFloat() * 0.1f; }
					case 1 -> { sound = SoundEvents.ENTITY_IRON_GOLEM_HURT; pitch = 0.28f + rand.nextFloat() * 0.1f; }
					case 2 -> { sound = SoundEvents.BLOCK_PISTON_EXTEND; pitch = 0.30f + rand.nextFloat() * 0.1f; }
					case 3 -> { sound = SoundEvents.BLOCK_IRON_DOOR_CLOSE; pitch = 0.32f + rand.nextFloat() * 0.12f; }
					default -> { sound = SoundEvents.BLOCK_CHAIN_BREAK; pitch = 0.35f + rand.nextFloat() * 0.1f; }
				}
				client.world.playSound(sx, sy, sz, sound, SoundCategory.AMBIENT, 0.9f, pitch, true);
			}

			droneSoundTimer++;
			if (droneSoundTimer >= 260 + rand.nextInt(120)) {
				droneSoundTimer = 0;
				double angle = rand.nextDouble() * Math.PI * 2.0;
				double sx = client.player.getX() + Math.cos(angle) * 12.0;
				double sz = client.player.getZ() + Math.sin(angle) * 12.0;
				SoundEvent ambient = rand.nextBoolean()
						? SoundEvents.AMBIENT_CAVE.value()
						: SoundEvents.AMBIENT_BASALT_DELTAS_MOOD.value();
				client.world.playSound(sx, client.player.getY(), sz, ambient, SoundCategory.AMBIENT, 0.45f, 0.5f, true);
			}

			// 4. Проверка взгляда на солнце/луну Сталина (не сквозь блоки)
			if (client.world.isSkyVisible(client.player.getBlockPos().up())) {
				float skyAngle = client.world.getSkyAngle(1.0F);
				double sunRad = skyAngle * Math.PI * 2.0;
				Vec3d sunDir = new Vec3d(-Math.sin(sunRad), Math.cos(sunRad), 0.0).normalize();
				Vec3d moonDir = sunDir.negate();
				Vec3d look = client.player.getRotationVec(1.0F).normalize();

				boolean seeSun = sunDir.y > -0.05 && look.dotProduct(sunDir) > 0.85;
				boolean seeMoon = moonDir.y > -0.05 && look.dotProduct(moonDir) > 0.85;
				lookingAtStalin = seeSun || seeMoon;
				if (lookingAtStalin) {
					client.inGameHud.setOverlayMessage(Text.literal("§4§lСталин следит за вами..."), false);
					if (!wasLookingAtStalin) {
						client.player.playSound(SoundEvents.AMBIENT_CAVE.value(), 0.9f, 0.5f);
					}
				}
			} else {
				lookingAtStalin = false;
			}
			wasLookingAtStalin = lookingAtStalin;
		});

		HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client.player == null || client.world == null) return;
			int w = drawContext.getScaledWindowWidth();
			int h = drawContext.getScaledWindowHeight();

			// Депрессивный фильтр и тёмная виньетка
			drawContext.fill(0, 0, w, h, 0x360D0F13);
			drawContext.fillGradient(0, 0, w, h / 4, 0xA8050608, 0x00050608);
			drawContext.fillGradient(0, h - h / 4, w, h, 0x00050608, 0xA8050608);

			// Полоска распорядка дня вверху экрана
			if (client.currentScreen == null) {
				long time = client.world.getTimeOfDay();
				String clock = GulagSchedule.formatClock(time);
				GulagSchedule.Phase phase = GulagSchedule.getPhase(time);
				String banner = "§f" + clock + "  |  " + phase.title;
				int bw = client.textRenderer.getWidth(banner) + 16;
				drawContext.fill(w / 2 - bw / 2, 4, w / 2 + bw / 2, 18, 0xAA121418);
				drawContext.drawBorder(w / 2 - bw / 2, 4, bw, 14, 0xFF555555);
				drawContext.drawCenteredTextWithShadow(client.textRenderer, Text.literal(banner), w / 2, 7, 0xFFFFFF);
			}

			if (client.player.hasStatusEffect(StatusEffects.DARKNESS)) {
				drawContext.fill(0, 0, w, h, 0x70101014);
				drawContext.drawCenteredTextWithShadow(
						client.textRenderer,
						Text.literal("§7§lН О С Т А Л Ь Г И Я . . ."),
						w / 2,
						h / 4,
						0xD0D0D0
				);
			}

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
