package com.gulagcraft;

import com.gulagcraft.block.ModBlockEntities;
import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.item.LeafletItem;
import com.gulagcraft.item.ModArmorMaterials;
import com.gulagcraft.item.ModItems;
import com.gulagcraft.network.OpenLeafletPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.VegetationPlacedFeatures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GulagCraftMod implements ModInitializer {
	public static final String MOD_ID = "gulagcraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Map<UUID, Integer> IDLE_TICKS = new HashMap<>();
	private static int leafletTickCounter = 0;
	private static int standTickCounter = 240; // первый стенд построится через 6 секунд после входа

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
					})
					.build()
	);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(OpenLeafletPayload.ID, OpenLeafletPayload.CODEC);

		ModArmorMaterials.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
		ModEntities.initialize();

		// Добавляем сибирские ели в заснеженные равнины
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS),
				GenerationStep.Feature.VEGETAL_DECORATION,
				VegetationPlacedFeatures.TREES_TAIGA
		);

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

			// 3 раза в минуту (каждые 400 тиков = 20 секунд) с неба падает листовка на случайном прогруженном чанке
			if (!players.isEmpty()) {
				leafletTickCounter++;
				if (leafletTickCounter >= 400) {
					leafletTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					ServerWorld world = target.getServerWorld();
					int chunkOffsetX = world.random.nextInt(7) - 3;
					int chunkOffsetZ = world.random.nextInt(7) - 3;
					int chunkX = (target.getBlockX() >> 4) + chunkOffsetX;
					int chunkZ = (target.getBlockZ() >> 4) + chunkOffsetZ;

					if (world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
						int dropX = (chunkX << 4) + world.random.nextInt(16);
						int dropZ = (chunkZ << 4) + world.random.nextInt(16);
						int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, dropX, dropZ);
						double dropY = Math.max(surfaceY + 24.0, target.getY() + 20.0);

						ItemStack leafletStack = LeafletItem.createWithRandomText(world.random);
						ItemEntity drop = new ItemEntity(world, dropX + 0.5, dropY, dropZ + 0.5, leafletStack);
						world.spawnEntity(drop);
					}
				}

				// Каждые 18 секунд ставим огромную 30-блоковую вышку с гигантским билбордом и казино рядом
				standTickCounter++;
				if (standTickCounter >= 360) {
					standTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					ServerWorld world = target.getServerWorld();
					if (world.getRegistryKey() == World.OVERWORLD) {
						double angle = world.random.nextDouble() * Math.PI * 2.0;
						double dist = 26.0 + world.random.nextDouble() * 18.0;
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

								// Фундамент 5x3
								for (int ox = -2; ox <= 2; ox++) {
									for (int oz = -1; oz <= 1; oz++) {
										BlockPos p = center.add(ox, -1, oz);
										world.setBlockState(p, (ox == 0 && oz == 0) ? Blocks.RED_WOOL.getDefaultState() : Blocks.STONE_BRICKS.getDefaultState(), 3);
									}
								}

								// Две стальные опоры высотой 30 блоков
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

								// Фонари и ядро огромного светящегося билборда на высоте y+24 (растягивается до y+30)
								world.setBlockState(center.add(-2, 29, 1), Blocks.GLOWSTONE.getDefaultState(), 3);
								world.setBlockState(center.add(2, 29, 1), Blocks.GLOWSTONE.getDefaultState(), 3);
								world.setBlockState(center.add(0, 24, 0), ModBlocks.BILLBOARD_CORE.getDefaultState(), 3);

								// Казино и громкоговоритель у подножия вышки
								world.setBlockState(center.add(-1, 0, 1), ModBlocks.GULAG_CASINO.getDefaultState(), 3);
								world.setBlockState(center.add(1, 0, 1), ModBlocks.PROPAGANDA_SPEAKER.getDefaultState(), 3);

								// Табличка с призывом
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
}
