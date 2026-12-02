package com.gulagcraft;

import com.gulagcraft.block.ModBlockEntities;
import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.entity.CosmicHandEntity;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.entity.WardenGuardEntity;
import com.gulagcraft.item.LeafletItem;
import com.gulagcraft.item.ModArmorMaterials;
import com.gulagcraft.item.ModItems;
import com.gulagcraft.network.CasinoResultPayload;
import com.gulagcraft.network.OpenCasinoPayload;
import com.gulagcraft.network.OpenLeafletPayload;
import com.gulagcraft.network.SpinCasinoPayload;
import com.gulagcraft.sound.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GulagCraftMod implements ModInitializer {
	public static final String MOD_ID = "gulagcraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Map<UUID, Integer> IDLE_TICKS = new HashMap<>();
	private static int leafletTickCounter = 0;
	private static int standTickCounter = 60; // первая 30м вышка строится через 1 сек после входа

	public static final ItemGroup GULAG_GROUP = Registry.register(
			Registries.ITEM_GROUP,
			Identifier.of(MOD_ID, "gulag_group"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(ModItems.GULAG_PICKAXE))
					.displayName(Text.translatable("itemGroup.gulagcraft.gulag_group"))
					.entries((context, entries) -> {
						entries.add(ModItems.GULAG_PICKAXE);
						entries.add(ModItems.GUARD_BATON);
						entries.add(ModItems.HANDCUFFS);
						entries.add(ModItems.USHANKA_HAT);
						entries.add(ModItems.PRISON_ROBE);
						entries.add(ModItems.BALANDA);
						entries.add(ModItems.CHIFIR);
						entries.add(ModItems.SOVIET_ICE_CREAM);
						entries.add(ModItems.DOCTOR_SAUSAGE);
						entries.add(ModItems.CANNED_SPRATS);
						entries.add(ModItems.VODKA_BOTTLE);
						entries.add(ModItems.BELOMOR_PACK);
						entries.add(ModItems.FOOD_COUPON);
						entries.add(ModItems.SOVIET_RADIO);
						entries.add(ModItems.RED_STAR_MEDAL);
						entries.add(ModItems.VORKUTA_TICKET);
						entries.add(ModItems.COLLECTIVIZATION_DECREE);
						entries.add(ModItems.LEAFLET);
						entries.add(ModItems.GULAG_CASINO);
						entries.add(ModItems.BILLBOARD_CORE);
						entries.add(ModItems.PROPAGANDA_SPEAKER);
						entries.add(ModItems.MONUMENT_BLOCK);
						entries.add(ModItems.BARBED_WIRE);
						entries.add(ModItems.SHTEFANOV_SPAWN_EGG);
						entries.add(ModItems.WARDEN_GUARD_SPAWN_EGG);
					})
					.build()
	);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(OpenLeafletPayload.ID, OpenLeafletPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenCasinoPayload.ID, OpenCasinoPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(CasinoResultPayload.ID, CasinoResultPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SpinCasinoPayload.ID, SpinCasinoPayload.CODEC);

		ModArmorMaterials.initialize();
		ModSounds.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
		ModEntities.initialize();

		// Обработка крутки в GUI казино на сервере
		ServerPlayNetworking.registerGlobalReceiver(SpinCasinoPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			BlockPos pos = payload.pos();
			context.server().execute(() -> handleCasinoSpin(player, pos));
		});

		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			IDLE_TICKS.put(player.getUuid(), 0);
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
			for (ServerPlayerEntity player : players) {
				if (player.getMainHandStack().isOf(ModItems.GULAG_PICKAXE)) {
					int ticks = IDLE_TICKS.getOrDefault(player.getUuid(), 0) + 1;
					if (ticks >= 300) {
						IDLE_TICKS.put(player.getUuid(), 0);
						player.sendMessage(Text.literal("§c[Надзиратель] §fЧё встал? Норма сама себя не выполнит!"), false);
						player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
					} else {
						IDLE_TICKS.put(player.getUuid(), ticks);
					}
				} else {
					IDLE_TICKS.put(player.getUuid(), 0);
				}
			}

			// В Сибири всегда идёт тихий снег
			ServerWorld overworld = server.getOverworld();
			if (!overworld.isRaining()) {
				overworld.setWeather(0, 6000, true, false);
			}

			// Листовки падают чаще: каждые 6 секунд (120 тиков) в прогруженном чанке рядом с игроком
			if (!players.isEmpty()) {
				leafletTickCounter++;
				if (leafletTickCounter >= 120) {
					leafletTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					ServerWorld world = target.getServerWorld();
					int chunkOffsetX = world.random.nextInt(5) - 2;
					int chunkOffsetZ = world.random.nextInt(5) - 2;
					int chunkX = (target.getBlockX() >> 4) + chunkOffsetX;
					int chunkZ = (target.getBlockZ() >> 4) + chunkOffsetZ;

					if (world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
						int dropX = (chunkX << 4) + world.random.nextInt(16);
						int dropZ = (chunkZ << 4) + world.random.nextInt(16);
						int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, dropX, dropZ);
						double dropY = Math.max(surfaceY + 22.0, target.getY() + 18.0);

						ItemStack leafletStack = LeafletItem.createWithRandomText(world.random);
						ItemEntity drop = new ItemEntity(world, dropX + 0.5, dropY, dropZ + 0.5, leafletStack);
						world.spawnEntity(drop);
					}
				}

				// Спавн 30-блоковых вышек с баннерами контракта ещё чаще: каждые 4 секунды (80 тиков)
				standTickCounter++;
				if (standTickCounter >= 80) {
					standTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					ServerWorld world = target.getServerWorld();
					if (world.getRegistryKey() == World.OVERWORLD) {
						double angle = world.random.nextDouble() * Math.PI * 2.0;
						double dist = 20.0 + world.random.nextDouble() * 28.0;
						int x = (int) Math.floor(target.getX() + Math.cos(angle) * dist);
						int z = (int) Math.floor(target.getZ() + Math.sin(angle) * dist);

						if (world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
							int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
							BlockPos center = new BlockPos(x, y, z);
							BlockPos ground = center.down();
							if (y > world.getBottomY() + 2
									&& y + 32 < world.getTopY()
									&& world.getBlockState(ground).isSolidBlock(world, ground)
									&& !world.getBlockState(ground).isOf(Blocks.RED_WOOL)
									&& world.getBlockState(center).isAir()) {

								for (int ox = -2; ox <= 2; ox++) {
									for (int oz = -1; oz <= 1; oz++) {
										BlockPos p = center.add(ox, -1, oz);
										world.setBlockState(p, (ox == 0 && oz == 0) ? Blocks.RED_WOOL.getDefaultState() : Blocks.STONE_BRICKS.getDefaultState(), 3);
									}
								}

								for (int h = 0; h < 30; h++) {
									boolean beam = (h % 6 == 0 || h == 29);
									BlockState colState = beam ? Blocks.IRON_BLOCK.getDefaultState() : Blocks.IRON_BARS.getDefaultState();
									world.setBlockState(center.add(-2, h, 0), colState, 3);
									world.setBlockState(center.add(2, h, 0), colState, 3);
									if (beam) {
										for (int bx = -1; bx <= 1; bx++) {
											world.setBlockState(center.add(bx, h, 0), Blocks.IRON_BLOCK.getDefaultState(), 3);
										}
									}
								}

								world.setBlockState(center.add(-2, 29, 1), Blocks.GLOWSTONE.getDefaultState(), 3);
								world.setBlockState(center.add(2, 29, 1), Blocks.GLOWSTONE.getDefaultState(), 3);
								world.setBlockState(center.add(0, 24, 0), ModBlocks.BILLBOARD_CORE.getDefaultState(), 3);

								world.setBlockState(center.add(-1, 0, 1), ModBlocks.GULAG_CASINO.getDefaultState(), 3);
								world.setBlockState(center.add(1, 0, 1), ModBlocks.PROPAGANDA_SPEAKER.getDefaultState(), 3);

								// Иногда рядом с вышкой дежурит 5-блоковый Надзиратель
								if (world.random.nextInt(3) == 0) {
									WardenGuardEntity guard = ModEntities.WARDEN_GUARD.create(world);
									if (guard != null) {
										guard.refreshPositionAndAngles(x + 3.0, y + 0.5, z + 2.0, 0, 0);
										world.spawnEntity(guard);
									}
								}

								BlockPos signPos = center.add(0, 0, 1);
								BlockState signState = Blocks.OAK_SIGN.getDefaultState();
								world.setBlockState(signPos, signState, 3);
								if (world.getBlockEntity(signPos) instanceof SignBlockEntity sign) {
									SignText text = new SignText()
											.withMessage(0, Text.literal("§4ПОДПИШИ"))
											.withMessage(1, Text.literal("§4КОНТРАКТ!"))
											.withMessage(2, Text.literal("ВЫПЛАТЫ"))
											.withMessage(3, Text.literal("СВОИМ!"));
									sign.setText(text, true);
									sign.markDirty();
									world.updateListeners(signPos, signState, signState, 3);
								}
							}
						}
					}
				}
			}
		});

		LOGGER.info("GulagCraft initialized!");
	}

	private static void handleCasinoSpin(ServerPlayerEntity player, BlockPos pos) {
		ServerWorld world = player.getServerWorld();
		if (player.getItemCooldownManager().isCoolingDown(ModItems.GULAG_CASINO)) {
			return;
		}
		player.getItemCooldownManager().set(ModItems.GULAG_CASINO, 40);

		int roll = world.random.nextInt(100);
		if (roll < 25) {
			int sym = world.random.nextInt(5);
			ItemStack[] prizes = {
					new ItemStack(ModItems.RED_STAR_MEDAL, 1),
					new ItemStack(Items.DIAMOND, 3),
					new ItemStack(ModItems.GULAG_PICKAXE, 1),
					new ItemStack(ModItems.SOVIET_ICE_CREAM, 2),
					new ItemStack(ModItems.VODKA_BOTTLE, 2)
			};
			ItemStack prize = prizes[sym];
			if (!player.getInventory().insertStack(prize.copy())) {
				player.dropItem(prize.copy(), false);
			}
			world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.1f);
			String msg = "§a§lДЖЕКПОТ! Выигрыш: " + prize.getName().getString() + " x" + prize.getCount();
			ServerPlayNetworking.send(player, new CasinoResultPayload(sym, sym, sym, true, msg));
		} else {
			int punishment = world.random.nextInt(6);
			int s1 = 5;
			int s2 = world.random.nextInt(5);
			int s3 = 5;
			String msg;

			// 0 и 1 — Космический шлепок (повышенный шанс!), 2..5 — остальные наказания
			switch (punishment) {
				case 0, 1 -> {
					s1 = 5; s2 = 5; s3 = 5;
					msg = "§4§lНАКАЗАНИЕ: КОСМИЧЕСКИЙ ШЛЕПОК! Смотри вверх!";
					CosmicHandEntity hand = ModEntities.COSMIC_HAND.create(world);
					if (hand != null) {
						hand.refreshPositionAndAngles(player.getX(), player.getY() + 27.0, player.getZ(), 0, 0);
						world.spawnEntity(hand);
					}
					player.sendMessage(Text.literal("§4§l✋ [КАЗИНО] §fВызван КОСМИЧЕСКИЙ ШЛЕПОК с орбиты!"), false);
				}
				case 2 -> {
					List<Integer> slots = new ArrayList<>();
					for (int i = 0; i < player.getInventory().main.size(); i++) {
						if (!player.getInventory().main.get(i).isEmpty()) slots.add(i);
					}
					if (!slots.isEmpty()) {
						int slot = slots.get(world.random.nextInt(slots.size()));
						ItemStack taken = player.getInventory().main.get(slot);
						int amt = Math.max(1, taken.getCount() / 2);
						String name = taken.getName().getString();
						taken.decrement(amt);
						msg = "§cКОНФИСКАЦИЯ: изъято " + name + " x" + amt;
					} else {
						player.damage(world.getDamageSources().magic(), 4.0f);
						msg = "§cШТРАФ ЗДОРОВЬЕМ (-2 сердца)!";
					}
					world.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.BLOCKS, 1.2f, 0.7f);
				}
				case 3 -> {
					player.damage(world.getDamageSources().lightningBolt(), 6.0f);
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 0));
					world.playSound(null, pos, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 1.5f, 0.8f);
					msg = "§cУДАР ТОКОМ 380 ВОЛЬТ!";
				}
				case 4 -> {
					int tx = player.getBlockX() + (world.random.nextBoolean() ? 180 : -180);
					int tz = player.getBlockZ() + (world.random.nextBoolean() ? 180 : -180);
					world.getChunk(tx >> 4, tz >> 4);
					int ty = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz);
					BlockPos land = new BlockPos(tx, ty, tz);
					if (world.getBlockState(land.down()).isLiquid() || world.getBlockState(land.down()).isAir()) {
						world.setBlockState(land.down(), Blocks.PACKED_ICE.getDefaultState(), 3);
					}
					player.requestTeleport(tx + 0.5, ty + 0.5, tz + 0.5);
					SnowGolemEntity g = EntityType.SNOW_GOLEM.create(world);
					if (g != null) {
						g.refreshPositionAndAngles(tx + 1.5, ty + 0.5, tz, 0, 0);
						g.setCustomName(Text.literal("§cКоллектор"));
						g.setCustomNameVisible(true);
						world.spawnEntity(g);
					}
					world.playSound(null, land, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.5f, 0.5f);
					msg = "§cССЫЛКА В ВОРКУТУ ЗА ДОЛГИ!";
				}
				default -> {
					WardenGuardEntity guard = ModEntities.WARDEN_GUARD.create(world);
					if (guard != null) {
						guard.refreshPositionAndAngles(pos.getX() + 2.5, pos.getY() + 1, pos.getZ(), 0, 0);
						guard.setTarget(player);
						world.spawnEntity(guard);
					}
					world.playSound(null, pos, SoundEvents.ENTITY_PILLAGER_AMBIENT, SoundCategory.HOSTILE, 1.5f, 0.5f);
					msg = "§cОБЛАВА! Вызван 5-метровый Надзиратель!";
				}
			}

			ServerPlayNetworking.send(player, new CasinoResultPayload(s1, s2, s3, false, msg));
		}
	}
}
