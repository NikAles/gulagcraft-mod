package com.gulagcraft;

import com.gulagcraft.block.ModBlockEntities;
import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.block.RailWorkBlock;
import com.gulagcraft.entity.BomberEntity;
import com.gulagcraft.entity.CosmicHandEntity;
import com.gulagcraft.entity.MilitaryVehicleEntity;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.entity.WardenGuardEntity;
import com.gulagcraft.entity.CampVendorEntity;
import com.gulagcraft.entity.ShtefanovEntity;
import com.gulagcraft.entity.PrisonerEntity;
import com.gulagcraft.item.LeafletItem;
import com.gulagcraft.item.ModArmorMaterials;
import com.gulagcraft.item.ModItems;
import com.gulagcraft.network.BuyItemPayload;
import com.gulagcraft.network.CasinoResultPayload;
import com.gulagcraft.network.OpenCasinoPayload;
import com.gulagcraft.network.OpenLeafletPayload;
import com.gulagcraft.network.OpenShopPayload;
import com.gulagcraft.network.OpenShtefanovPayload;
import com.gulagcraft.network.ShtefanovQuestPayload;
import com.gulagcraft.network.ShtefanovResultPayload;
import com.gulagcraft.network.SpinCasinoPayload;
import com.gulagcraft.sound.ModSounds;
import com.gulagcraft.util.GulagSchedule;
import com.gulagcraft.world.CampBuilder;
import com.gulagcraft.world.CampChores;
import com.gulagcraft.world.GulagCampState;
import com.gulagcraft.world.RailConstruction;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.inventory.Inventory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Hand;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

public class GulagCraftMod implements ModInitializer {
	public static final String MOD_ID = "gulagcraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Map<UUID, Integer> IDLE_TICKS = new HashMap<>();
	private static final Set<UUID> GUARD_WARNED = new HashSet<>();
	private static final Map<UUID, BlockPos> LAST_CARRY_POSITION = new HashMap<>();
	private static final Map<UUID, Long> RAIL_LAST_HIT = new HashMap<>();
	private static long urgentRailWorkUntil = 0;
	private static long rollCallUntil = 0;

	private static int leafletTickCounter = 0;
	private static int standTickCounter = 60;
	private static int bomberTickCounter = 300;
	private static int vehicleTickCounter = 180;
	private static int distantEventCounter = 120;
	private static int windCounter = 1800;
	private static int railDecayCounter = 0;
	private static GulagSchedule.Phase lastPhase = null;

	public static final ItemGroup GULAG_GROUP = Registry.register(
			Registries.ITEM_GROUP,
			Identifier.of(MOD_ID, "gulag_group"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(ModItems.GULAG_PICKAXE))
					.displayName(Text.translatable("itemGroup.gulagcraft.gulag_group"))
					.entries((context, entries) -> {
						entries.add(ModItems.LABOR_DAY);
						entries.add(ModItems.GULAG_PICKAXE);
						entries.add(ModItems.TRACK_HAMMER);
						entries.add(ModItems.TRACK_WRENCH);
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
						entries.add(ModItems.PRISONER_SPAWN_EGG);
						entries.add(ModItems.CAMP_VENDOR_SPAWN_EGG);
					})
					.build()
	);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(OpenLeafletPayload.ID, OpenLeafletPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenCasinoPayload.ID, OpenCasinoPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(CasinoResultPayload.ID, CasinoResultPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SpinCasinoPayload.ID, SpinCasinoPayload.CODEC);

		PayloadTypeRegistry.playS2C().register(OpenShopPayload.ID, OpenShopPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(BuyItemPayload.ID, BuyItemPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenShtefanovPayload.ID, OpenShtefanovPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ShtefanovQuestPayload.ID, ShtefanovQuestPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ShtefanovResultPayload.ID, ShtefanovResultPayload.CODEC);

		ModArmorMaterials.initialize();
		ModSounds.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
		ModEntities.initialize();

		// Строим стартовый огороженный лагерь при первом входе игрока
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerWorld overworld = server.getOverworld();
			GulagCampState state = GulagCampState.getServerState(overworld);
			ServerPlayerEntity player = handler.player;
			if (!state.campBuilt) {
				BlockPos spawn = overworld.getSpawnPos();
				int surfaceY = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
				BlockPos center = new BlockPos(spawn.getX(), Math.max(64, surfaceY), spawn.getZ());
				CampBuilder.buildStarterCamp(overworld, center);
				state.campBuilt = true;
				state.railUpgraded = true;
				state.railSchema = 1;
				state.nailSuppliesSeeded = true;
				state.campCenter = center;
				state.markDirty();
				player.requestTeleport(center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 4.0);
				player.sendMessage(Text.literal("§4§l[ЛАГЕРЬ «ВОРКУТА-1»] §fДобро пожаловать. Общий барак находится на северо-западе."), false);
			}
			if (state.issuedStarterKits.add(player.getUuid())) {
				issueCampKit(player);
				state.markDirty();
			}
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			// Fabric also reports transfers that create a new player without a death.
			if (alive) return;
			GulagCampState state = GulagCampState.getServerState(newPlayer.getServer().getOverworld());
			if (!state.campBuilt) return;
			issueCampKit(newPlayer);
			if (state.issuedStarterKits.add(newPlayer.getUuid())) state.markDirty();
		});

		// Обработка казино
		ServerPlayNetworking.registerGlobalReceiver(SpinCasinoPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			BlockPos pos = payload.pos();
			context.server().execute(() -> {
				if (player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64
						&& player.getWorld().getBlockState(pos).isOf(ModBlocks.GULAG_CASINO)) handleCasinoSpin(player, pos);
			});
		});

		// Обработка покупок в Лавке Завхоза
		ServerPlayNetworking.registerGlobalReceiver(BuyItemPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			int idx = payload.itemIndex();
			context.server().execute(() -> {
				if (!player.getWorld().getEntitiesByClass(CampVendorEntity.class, player.getBoundingBox().expand(6), e -> e.isAlive()).isEmpty()) handleShopBuy(player, idx);
			});
		});

		// Обработка квестов у Штефанова
		ServerPlayNetworking.registerGlobalReceiver(ShtefanovQuestPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			context.server().execute(() -> {
				if (!player.getWorld().getEntitiesByClass(ShtefanovEntity.class, player.getBoundingBox().expand(6), e -> e.isAlive()).isEmpty()) handleShtefanovQuest(player);
			});
		});

		// Добыча угля/камня: сброс простоя + начисление Трудодней + восстановление угольного забоя
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (!world.isClient && world instanceof ServerWorld sw && world.getRegistryKey() == World.OVERWORLD) {
				GulagCampState camp = GulagCampState.getServerState(sw);
				BlockPos relative = pos.subtract(camp.campCenter);
				boolean mine = camp.campBuilt && relative.getX() >= -21 && relative.getX() <= -13
						&& relative.getZ() >= -3 && relative.getZ() <= 5 && relative.getY() >= 0 && relative.getY() <= 4;
				if (mine && state.isOf(Blocks.COAL_ORE)) {
					camp.coalRegrowth.put(pos.toImmutable(), sw.getTime() + 300);
					camp.markDirty();
					if (GulagSchedule.getPhase(sw.getTimeOfDay()).workShift && !player.isCreative() && !player.isSpectator()) {
						camp.mineStrain = Math.min(6, camp.mineStrain + 1);
						camp.markDirty();
						IDLE_TICKS.put(player.getUuid(), 0);
						stopGuardPursuit(sw, player);
						giveLaborDays(player, 1);
						player.sendMessage(Text.literal("§a+1 Трудодень §7(добыча угля)"), true);
						if (camp.mineStrain == 4) {
							sw.playSound(null, pos, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 1.2f, 0.55f);
							player.sendMessage(Text.literal("§eСтойки трещат. Ударь молотком по бревну входной рамы (ПКМ)."), true);
						}
						if (camp.mineStrain >= 6) {
							player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 160, 0));
							player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 50, 0));
							sw.playSound(null, pos, SoundEvents.BLOCK_GRAVEL_BREAK, SoundCategory.BLOCKS, 0.8f, 0.6f);
							player.sendMessage(Text.literal("§8Крепь ослабла! Укрепи стойку у забоя путевым молотком."), true);
						}
					}
				}
			}
		});

		// Укладка рельсов на стройке железной дороги: сброс простоя +2 Трудодня
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			BlockPos struck = hitResult.getBlockPos();
			if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw
					&& world.getRegistryKey() == World.OVERWORLD && CampChores.interact(sw, GulagCampState.getServerState(sw), sp, struck))
				return ActionResult.SUCCESS;
			boolean timberRepair = world.getBlockState(struck).isOf(Blocks.STRIPPED_SPRUCE_LOG) && player.getMainHandStack().isOf(ModItems.TRACK_HAMMER);
			if (hand == Hand.MAIN_HAND && (world.getBlockState(struck).isOf(ModBlocks.MINE_SUPPORT) || timberRepair)) {
				if (world.isClient) return ActionResult.SUCCESS;
				if (player instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw) {
					GulagCampState camp = GulagCampState.getServerState(sw);
					BlockPos local = struck.subtract(camp.campCenter);
					boolean frame = timberRepair && (local.getX() == -19 || local.getX() == -15) && local.getZ() == 5 && local.getY() >= 0 && local.getY() <= 3;
					if (!frame && timberRepair) return ActionResult.PASS;
					if (camp.campBuilt && (frame || struck.equals(camp.campCenter.add(-12, 0, 3)))) {
						if (!sp.getMainHandStack().isOf(ModItems.TRACK_HAMMER)) sp.sendMessage(Text.literal("§eДля укрепления стойки нужен путевой молоток."), true);
						else if (camp.mineStrain < 4) sp.sendMessage(Text.literal("§7Крепь пока держится."), true);
						else {
							camp.mineStrain = 0; camp.markDirty();
							sp.removeStatusEffect(StatusEffects.MINING_FATIGUE);
							sp.swingHand(Hand.MAIN_HAND, true);
							giveLaborDays(sp, 2);
							sw.playSound(null, hitResult.getBlockPos(), SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.9f, 0.8f);
							sp.sendMessage(Text.literal("§aКрепь укреплена: +2 трудодня."), true);
						}
					}
				}
				return ActionResult.SUCCESS;
			}
			BlockState clicked = world.getBlockState(hitResult.getBlockPos());
			if (hand == Hand.MAIN_HAND && (clicked.isOf(ModBlocks.SUPPLY_CRATE) || clicked.isOf(ModBlocks.SLEEPER_CRATE)
					|| clicked.isOf(ModBlocks.RAIL_CRATE) || clicked.isOf(ModBlocks.FASTENER_CRATE))) {
				if (world.isClient) return ActionResult.SUCCESS;
				if (player instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw) takeSupply(sp, sw, hitResult);
				return ActionResult.SUCCESS;
			}
			if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && world.getRegistryKey() == World.OVERWORLD) {
				GulagCampState camp = GulagCampState.getServerState(sp.getServer().getOverworld());
				if (camp.campBuilt && hitResult.getBlockPos().equals(camp.campCenter.add(-11, 0, 6))
						&& world.getBlockState(hitResult.getBlockPos()).isOf(Blocks.BARREL) && sp.getMainHandStack().isOf(Items.COAL)) {
					if (consumeItems(sp, Items.COAL, 8)) {
						int previous = camp.coalDelivered;
						camp.coalDelivered += 8;
						camp.markDirty();
						giveLaborDays(sp, 5);
						if (previous / 24 < camp.coalDelivered / 24) sp.getInventory().offerOrDrop(new ItemStack(ModItems.BALANDA));
						sp.sendMessage(Text.literal("§aСдано 8 угля: +5 трудодней. Всего сдано: " + camp.coalDelivered), true);
					} else sp.sendMessage(Text.literal("§eДля сдачи нужны 8 кусков угля."), true);
					return ActionResult.SUCCESS;
				}
			}
			if (hand != Hand.MAIN_HAND || !world.getBlockState(hitResult.getBlockPos()).isOf(ModBlocks.RAIL_WORK)) return ActionResult.PASS;
			if (world.isClient) return ActionResult.SUCCESS;
			if (!(player instanceof ServerPlayerEntity sp) || world.getRegistryKey() != World.OVERWORLD || player.isCreative() || player.isSpectator()) return ActionResult.PASS;
			GulagCampState camp = GulagCampState.getServerState(sp.getServer().getOverworld());
			BlockPos pos = hitResult.getBlockPos();
			BlockPos relative = pos.subtract(camp.campCenter);
			if (!camp.campBuilt || relative.getX() < 7 || relative.getX() > 9 || relative.getY() != 0 || relative.getZ() != camp.railFront) {
				sp.sendMessage(Text.literal("§7Здесь путь готов. Работай на переднем участке."), true);
				return ActionResult.SUCCESS;
			}
			if (!GulagSchedule.getPhase(world.getTimeOfDay()).workShift) {
				sp.sendMessage(Text.literal("§7Работы на пути начнутся в смену."), true);
				return ActionResult.SUCCESS;
			}
			int step = world.getBlockState(pos).get(RailWorkBlock.STEP);
			BlockPos section = camp.campCenter.add(7, 0, relative.getZ());
			for (int part = 0; part < 3; part++) {
				BlockState piece = world.getBlockState(section.add(part, 0, 0));
				if (!piece.isOf(ModBlocks.RAIL_WORK) || piece.get(RailWorkBlock.STEP) != step) {
					sp.sendMessage(Text.literal("§eУчасток повреждён или перекрыт. Освободи его и отойди, чтобы бригада восстановила разметку."), true);
					return ActionResult.SUCCESS;
				}
			}
			ItemStack tool = sp.getMainHandStack();
			boolean rightTool = switch (step) {
				case 0 -> tool.isOf(ModItems.CARRY_SLEEPER);
				case 1 -> tool.isOf(ModItems.CARRY_RAIL);
				case 2 -> tool.isOf(ModItems.CARRY_NAILS);
				case 3 -> tool.isOf(ModItems.TRACK_HAMMER) || tool.getItem() instanceof PickaxeItem;
				case 4 -> tool.isOf(ModItems.TRACK_WRENCH);
				default -> false;
			};
			if (!rightTool) {
				String hint = switch (step) {
					case 0 -> "§eВозьми шпалу из нижней части ящика.";
					case 1 -> "§eПринеси рельс из средней части ящика.";
					case 2 -> "§eПринеси крепления из верхней части ящика.";
					case 3 -> "§eЗабей крепления путевым молотком или киркой.";
					case 4 -> "§eЗатяни болты путевым ключом.";
					default -> "§7Участок уже готов.";
				};
				sp.sendMessage(Text.literal(hint), true);
				return ActionResult.SUCCESS;
			}
			long now = world.getTime();
			if (now - RAIL_LAST_HIT.getOrDefault(sp.getUuid(), -100L) < 12) return ActionResult.SUCCESS;
			RAIL_LAST_HIT.put(sp.getUuid(), now);
			if (step < 3) tool.decrement(1);
			int next = step + 1;
			BlockPos start = camp.campCenter.add(7, 0, relative.getZ());
			for (int part = 0; part < 3; part++) {
				BlockPos piece = start.add(part, 0, 0);
				BlockState pieceState = world.getBlockState(piece);
				if (pieceState.isOf(ModBlocks.RAIL_WORK)) world.setBlockState(piece, pieceState.with(RailWorkBlock.STEP, next), 3);
			}
			sp.swingHand(Hand.MAIN_HAND, true);
			if (camp.storyStage == 2 && relative.getZ() > camp.storyLastRailZ) {
				camp.storyLastRailZ = relative.getZ();
				camp.storyRailWork++;
				camp.markDirty();
			}
			world.playSound(null, pos, step == 0 ? SoundEvents.BLOCK_WOOD_PLACE : SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.45f, step == 4 ? 1.6f : 1.1f);
			((ServerWorld) world).spawnParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 5, 0.3, 0.1, 0.3, 0.04);
			IDLE_TICKS.put(sp.getUuid(), 0);
			stopGuardPursuit((ServerWorld) world, sp);
			if (step == 4) {
				camp.railFront++;
				camp.markDirty();
				boolean urgent = now < urgentRailWorkUntil;
				giveLaborDays(sp, urgent ? 3 : 2);
				sp.sendMessage(Text.literal(urgent ? "§a+3 трудодня §7— срочный участок закреплён" : "§a+2 трудодня §7— участок закреплён"), true);
				if (!urgent && world.random.nextInt(6) == 0) {
					urgentRailWorkUntil = now + 600;
					for (ServerPlayerEntity nearby : sp.getServer().getPlayerManager().getPlayerList()) {
						if (nearby.getWorld() == world && nearby.getBlockPos().isWithinDistance(sp.getBlockPos(), 35))
							nearby.sendMessage(Text.literal("§c[БРИГАДИР] §fСрочный приказ! 30 секунд чиним путь: за каждый участок +3 трудодня."), false);
					}
				}
			} else {
				String nextTask = switch (step) {
					case 0 -> "§7Шпала на месте. Принеси рельс.";
					case 1 -> "§7Рельс уложен. Принеси гвозди.";
					case 2 -> "§7Крепления на месте. Забей их молотком.";
					default -> "§7Крепления забиты. Затяни болты ключом.";
				};
				sp.sendMessage(Text.literal(nextTask), true);
			}
			return ActionResult.SUCCESS;
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerWorld overworld = server.getOverworld();
			GulagCampState campState = GulagCampState.getServerState(overworld);
			List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
			if (campState.campBuilt && !players.isEmpty() && overworld.getTime() % 40 == 0) CampChores.tick(overworld, campState);
			if (campState.campBuilt && (!campState.crewExpanded || campState.crewPopulationVersion < 2) && !players.isEmpty() && overworld.getTime() % 100 == 0
					&& players.stream().anyMatch(p -> p.getWorld() == overworld && p.getBlockPos().isWithinDistance(campState.campCenter, 32))) {
				CampBuilder.expandCrew(overworld, campState);
			}
			if (campState.campBuilt && !campState.railUpgraded && overworld.getTime() % 40 == 0
					&& overworld.getChunkManager().isChunkLoaded(campState.campCenter.getX() >> 4, campState.campCenter.getZ() >> 4)) {
				upgradeOldWorksite(overworld, campState);
			}
			if (campState.campBuilt && campState.railUpgraded && overworld.getTime() % 40 == 0) RailConstruction.tick(overworld, campState);

			// Регенерация угольного забоя
			if (overworld.getTime() % 20 == 0 && !campState.coalRegrowth.isEmpty()) {
				Iterator<Map.Entry<BlockPos, Long>> it = campState.coalRegrowth.entrySet().iterator();
				while (it.hasNext()) {
					Map.Entry<BlockPos, Long> entry = it.next();
					if (entry.getValue() <= overworld.getTime()) {
						BlockPos p = entry.getKey();
						if (overworld.getChunkManager().isChunkLoaded(p.getX() >> 4, p.getZ() >> 4)
								&& (overworld.getBlockState(p).isAir() || overworld.getBlockState(p).isOf(Blocks.SNOW))
								&& overworld.getOtherEntities(null, new Box(p), e -> e.isAlive()).isEmpty()) {
							overworld.setBlockState(p, Blocks.COAL_ORE.getDefaultState(), 3);
							it.remove();
							campState.markDirty();
						}
					}
				}
			}


			// Проверка смены фазы распорядка дня
			GulagSchedule.Phase phase = GulagSchedule.getPhase(overworld.getTimeOfDay());
			if (lastPhase != phase && !players.isEmpty()) {
				boolean startRollCall = phase == GulagSchedule.Phase.MORNING && lastPhase != null;
				lastPhase = phase;
				if (startRollCall && campState.campBuilt) {
					formRollCall(overworld, campState, players);
					BlockPos speaker = campState.campCenter.add(0, 4, -25);
					overworld.playSound(null, speaker, ModSounds.SOVIET_ANTHEM, SoundCategory.RECORDS, 4.0f, 1.0f);
				}
				server.getPlayerManager().broadcast(Text.literal("§e[РАСПОРЯДОК] §fНачалась фаза: " + phase.title), false);
				if (phase.workShift || phase == GulagSchedule.Phase.MORNING) {
					for (ServerPlayerEntity p : players) {
						overworld.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 1.5f, 0.7f);
					}
				}
			}

			// Контроль Надзирателей за работой / ночным режимом + усталость с кайлом
			for (ServerPlayerEntity player : players) {
				if (overworld.getTime() % 20 == 0 && carryingMaterial(player))
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 0, true, false, true));
				BlockPos workBase = campState.outpostZ == 0 ? campState.campCenter : campState.campCenter.add(15, 0, campState.outpostZ);
				boolean insideCamp = player.getWorld() == overworld && campState.campBuilt &&
						(player.getBlockPos().isWithinDistance(campState.campCenter, 30) || player.getBlockPos().isWithinDistance(workBase, 30));
				if (player.getWorld() == overworld && campState.campBuilt && !player.isCreative() && !player.isSpectator()) {
					double dx = player.getX() - campState.campCenter.getX();
					double dz = player.getZ() - campState.campCenter.getZ();
					double originalDistance = Math.sqrt(dx * dx + dz * dz);
					double baseX = player.getX() - workBase.getX();
					double baseZ = player.getZ() - workBase.getZ();
					double activeDistance = Math.sqrt(baseX * baseX + baseZ * baseZ);
					double distance = Math.min(originalDistance, activeDistance);
					int stage = campState.getQuestStage(player.getUuid());
					if (stage == 4 && originalDistance >= 110 && (campState.outpostZ == 0 || activeDistance >= 70)) {
						campState.setQuestStage(player.getUuid(), 5);
						player.sendMessage(Text.literal("§6§lПОБЕГ УДАЛСЯ! §fШтефанов помог пройти через тундру. Теперь ты свободен."), false);
						overworld.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.0f);
					} else if (stage < 5 && distance >= 50 && overworld.getTime() % 80 == 0) {
						if (distance >= 65) {
							player.damage(overworld.getDamageSources().freeze(), stage == 4 ? 1.0f : 4.0f);
							player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, stage == 4 ? 0 : 1));
							player.sendMessage(Text.literal(stage == 4 ? "§bМетель бьёт в лицо. Держись курса — укрытие уже близко." : "§bСмертельный холод! Вернись или подготовь побег со Штефановым."), true);
						} else player.sendMessage(Text.literal("§bЗа лагерем начинается опасная зона холода."), true);
					}
				}
				if (!player.isCreative() && !player.isSpectator() && insideCamp && phase.workShift) {
					if (overworld.getTime() % 20 == 0) {
						BlockPos previous = LAST_CARRY_POSITION.put(player.getUuid(), player.getBlockPos().toImmutable());
						boolean hauling = carryingMaterial(player) && previous != null && !previous.equals(player.getBlockPos());
						if (hauling) {
							IDLE_TICKS.put(player.getUuid(), 0);
							stopGuardPursuit(overworld, player);
						} else {
							int idle = IDLE_TICKS.getOrDefault(player.getUuid(), 0) + 20;
							if (idle >= 600 && !GUARD_WARNED.contains(player.getUuid())) {
								WardenGuardEntity guard = findObservingGuard(overworld, player);
								if (guard != null) {
									GUARD_WARNED.add(player.getUuid());
									idle = 600;
									player.sendMessage(Text.literal("§6[Надзиратель] §fЭй! За работу, пока не получил дубинкой!"), false);
								}
							}
							if (idle >= 1100 && GUARD_WARNED.contains(player.getUuid())) {
								WardenGuardEntity guard = findObservingGuard(overworld, player);
								if (guard != null) {
									guard.supervise(player);
									player.sendMessage(Text.literal("§4[Надзиратель] §fПредупреждал, бездельник!"), false);
									idle = 700;
								} else idle = 1080;
							}
							IDLE_TICKS.put(player.getUuid(), idle);
						}
					}
				} else {
					IDLE_TICKS.put(player.getUuid(), 0);
					LAST_CARRY_POSITION.remove(player.getUuid());
					if (player.getWorld() == overworld) stopGuardPursuit(overworld, player);
				}

				// Если отбой ночью, а игрок гуляет по двору далеко от барака
				if (!player.isCreative() && !player.isSpectator() && insideCamp && phase.sleepTime && !player.isSleeping()) {
					if (overworld.getTime() % 200 == 0) {
						BlockPos barrackPos = campState.outpostZ != 0 && player.getBlockPos().isWithinDistance(workBase, 30)
								? workBase : campState.campCenter.add(-15, 0, -17);
						if (!player.getBlockPos().isWithinDistance(barrackPos, 9)) {
							player.sendMessage(Text.literal("§4[Надзиратель] §fОтбой, скотина! Быстро на нары в барак!"), true);
						}
					}
				}
			}

			// Open a window in the cloud cover from dinner to the end of the first night watch.
			long clock = Math.floorMod(overworld.getTimeOfDay(), 24000);
			boolean clearNight = campState.campBuilt && clock >= 13000 && clock < 18300;
			if (clearNight && overworld.isRaining()) overworld.setWeather(5400, 0, false, false);
			else if (!clearNight && !overworld.isRaining()) overworld.setWeather(0, 6000, true, false);

			if (!players.isEmpty()) {
				if (++windCounter >= 1800) {
					windCounter = 0;
					List<ServerPlayerEntity> local = players.stream().filter(p -> p.getWorld() == overworld).toList();
					if (!local.isEmpty()) {
						ServerPlayerEntity listener = local.get(overworld.random.nextInt(local.size()));
						// Broad radius keeps the long recording audible while players move.
						overworld.playSound(null, listener.getBlockPos(), ModSounds.CAMP_WIND, SoundCategory.AMBIENT, 32.0f, 1.0f);
					}
				}
				// 1. Листовки с неба (каждые 6 секунд)
				leafletTickCounter++;
				if (leafletTickCounter >= 120) {
					leafletTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					ServerWorld world = target.getServerWorld();
					int chunkX = (target.getBlockX() >> 4) + (world.random.nextInt(5) - 2);
					int chunkZ = (target.getBlockZ() >> 4) + (world.random.nextInt(5) - 2);
					if (world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
						int dropX = (chunkX << 4) + world.random.nextInt(16);
						int dropZ = (chunkZ << 4) + world.random.nextInt(16);
						int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, dropX, dropZ);
						double dropY = Math.max(surfaceY + 22.0, target.getY() + 18.0);
						ItemEntity drop = new ItemEntity(world, dropX + 0.5, dropY, dropZ + 0.5, LeafletItem.createWithRandomText(world.random));
						world.spawnEntity(drop);
					}
				}

				// 2. Вышки 30м с баннерами контракта за пределами лагеря
				standTickCounter++;
				if (standTickCounter >= 100) {
					standTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					ServerWorld world = target.getServerWorld();
					if (world.getRegistryKey() == World.OVERWORLD) {
						double angle = world.random.nextDouble() * Math.PI * 2.0;
						double dist = 36.0 + world.random.nextDouble() * 28.0;
						int x = (int) Math.floor(target.getX() + Math.cos(angle) * dist);
						int z = (int) Math.floor(target.getZ() + Math.sin(angle) * dist);
						BlockPos candidate = new BlockPos(x, 68, z);
						// Не строим вышки прямо внутри стартового лагеря!
						boolean outsideCamp = !campState.campBuilt || !candidate.isWithinDistance(campState.campCenter, 34);
						if (outsideCamp && world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
							int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
							BlockPos center = new BlockPos(x, y, z);
							BlockPos ground = center.down();
							if (y > world.getBottomY() + 2 && y + 32 < world.getTopY()
									&& world.getBlockState(ground).isSolidBlock(world, ground)
									&& !world.getBlockState(ground).isOf(Blocks.RED_WOOL)
									&& world.getBlockState(center).isAir()) {
								buildBillboardTower(world, center);
							}
						}
					}
				}

				// 3. ВНЕШНИЙ ИВЕНТ: Пролетающий 3D-бомбардировщик с громким реальным рёвом моторов
				bomberTickCounter++;
				if (bomberTickCounter >= 750) {
					bomberTickCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					BomberEntity bomber = ModEntities.BOMBER.create(overworld);
					if (bomber != null) {
						double dirX = overworld.random.nextBoolean() ? 0.85 : -0.85;
						double startX = target.getX() - Math.signum(dirX) * 28.0;
						double startZ = target.getZ() + (overworld.random.nextDouble() - 0.5) * 8.0;
						bomber.refreshPositionAndAngles(startX, target.getY() + 22.0, startZ, 0, 0);
						bomber.setVelocity(new Vec3d(dirX, 0, 0));
						overworld.spawnEntity(bomber);
					}
				}

				// 4. ВНЕШНИЙ ИВЕНТ: Военная техника (Танк / Грузовик) проезжает по дороге мимо лагеря
				vehicleTickCounter++;
				if (vehicleTickCounter >= 560) {
					vehicleTickCounter = 0;
					BlockPos roadBase = campState.campBuilt
							? campState.campCenter.add(0, 0, 34)
							: players.get(0).getBlockPos().add(0, 0, 34);
					MilitaryVehicleEntity veh = ModEntities.MILITARY_VEHICLE.create(overworld);
					if (veh != null) {
						boolean leftToRight = overworld.random.nextBoolean();
						double vx = leftToRight ? 0.36 : -0.36;
						double sx = roadBase.getX() + (leftToRight ? -36.0 : 36.0);
						double sz = roadBase.getZ() + (overworld.random.nextDouble() - 0.5) * 4.0;
						int sy = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) sx, (int) sz);
						veh.setTank(overworld.random.nextBoolean());
						veh.refreshPositionAndAngles(sx, Math.max(64, sy), sz, 0, 0);
						veh.setVelocity(new Vec3d(vx, 0, 0));
						overworld.spawnEntity(veh);
					}
				}

				// 5. ВНЕШНИЙ ИВЕНТ: Выстрелы и ругань/крики реальных заводчан вдалеке
				distantEventCounter++;
				if (distantEventCounter >= 700 + overworld.random.nextInt(300)) {
					distantEventCounter = 0;
					ServerPlayerEntity target = players.get(overworld.random.nextInt(players.size()));
					double ang = overworld.random.nextDouble() * Math.PI * 2.0;
					double dist = 22.0 + overworld.random.nextDouble() * 10.0;
					BlockPos soundPos = target.getBlockPos().add((int) (Math.cos(ang) * dist), 2, (int) (Math.sin(ang) * dist));
					int ambientPick = overworld.random.nextInt(4);
					if (ambientPick == 0) {
						overworld.playSound(null, soundPos, ModSounds.DISTANT_WAR, SoundCategory.AMBIENT, 2.4f, 0.95f);
					} else if (ambientPick == 1) {
						// Recorded human voice, emitted from a point beyond the yard.
						overworld.playSound(null, soundPos, ModSounds.DISTANT_WORKERS, SoundCategory.AMBIENT, 2.4f, 1.0f);
					} else {
						overworld.playSound(null, soundPos, ModSounds.WORKYARD, SoundCategory.AMBIENT, 2.4f, 1.0f);
					}
				}
			}
		});

		LOGGER.info("GulagCraft initialized!");
	}

	private static void stopGuardPursuit(ServerWorld world, net.minecraft.entity.player.PlayerEntity player) {
		GUARD_WARNED.remove(player.getUuid());
		for (WardenGuardEntity guard : world.getEntitiesByClass(WardenGuardEntity.class, player.getBoundingBox().expand(40), g -> g.getTarget() == player))
			guard.releaseSupervision(player);
	}

	public static boolean isRollCall(ServerWorld world) {
		return world.getTime() < rollCallUntil;
	}

	private static void formRollCall(ServerWorld world, GulagCampState camp, List<ServerPlayerEntity> players) {
		List<net.minecraft.entity.Entity> participants = new ArrayList<>();
		for (ServerPlayerEntity player : players) if (player.getWorld() == world && !player.isSpectator() && camp.getQuestStage(player.getUuid()) < 5) participants.add(player);
		Set<UUID> seen = new HashSet<>();
		BlockPos base = camp.campCenter;
		List<BlockPos> centres = new ArrayList<>();
		centres.add(base);
		if (camp.outpostZ > 0) centres.add(base.add(15, 0, camp.outpostZ));
		for (BlockPos centre : centres) {
			for (PrisonerEntity worker : world.getEntitiesByClass(PrisonerEntity.class, new Box(centre).expand(34), e -> e.isAlive()))
				if (seen.add(worker.getUuid())) participants.add(worker);
			for (ShtefanovEntity worker : world.getEntitiesByClass(ShtefanovEntity.class, new Box(centre).expand(34), e -> e.isAlive()))
				if (seen.add(worker.getUuid())) participants.add(worker);
		}
		int index = 0;
		for (int z = 10; z <= 24 && index < participants.size(); z += 2) for (int x = -10; x <= 10 && index < participants.size(); x += 4) {
			BlockPos p = base.add(x, 0, z);
			if (!world.getBlockState(p).isAir() || !world.getBlockState(p.up()).isAir() || !world.getBlockState(p.down()).isSolidBlock(world, p.down())) continue;
			if (!world.getOtherEntities(null, new Box(p).expand(0.3), e -> e.isAlive()).isEmpty()) continue;
			net.minecraft.entity.Entity entity = participants.get(index++);
			entity.requestTeleport(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
			if (entity instanceof ServerPlayerEntity player) {
				IDLE_TICKS.put(player.getUuid(), 0);
				stopGuardPursuit(world, player);
				player.sendMessage(Text.literal("§e[ПЕРЕКЛИЧКА] §fВсе в строй!"), false);
			}
		}
		rollCallUntil = world.getTime() + 200;
	}

	private static WardenGuardEntity findObservingGuard(ServerWorld world, ServerPlayerEntity player) {
		return world.getEntitiesByClass(WardenGuardEntity.class, player.getBoundingBox().expand(18),
				g -> g.isAlive() && g.getTarget() == null && !g.isIgnoring(player) && g.canSee(player))
				.stream().min(java.util.Comparator.comparingDouble(g -> g.squaredDistanceTo(player))).orElse(null);
	}

	public static void onSupervisionStrike(net.minecraft.entity.player.PlayerEntity player) {
		IDLE_TICKS.put(player.getUuid(), 700);
	}

	public static void onGuardBribe(net.minecraft.entity.player.PlayerEntity player) {
		IDLE_TICKS.put(player.getUuid(), 0);
		GUARD_WARNED.remove(player.getUuid());
	}

	private static boolean isCarriedMaterial(ItemStack stack) {
		return stack.isOf(ModItems.CARRY_SLEEPER) || stack.isOf(ModItems.CARRY_RAIL) || stack.isOf(ModItems.CARRY_NAILS);
	}

	private static boolean carryingMaterial(ServerPlayerEntity player) {
		if (isCarriedMaterial(player.getOffHandStack())) return true;
		for (ItemStack stack : player.getInventory().main) if (isCarriedMaterial(stack)) return true;
		return false;
	}

	private static void takeSupply(ServerPlayerEntity player, ServerWorld world, BlockHitResult hit) {
		GulagCampState camp = GulagCampState.getServerState(player.getServer().getOverworld());
		BlockPos pos = hit.getBlockPos();
		BlockPos original = camp.campCenter.add(6, 0, 2);
		BlockPos forward = camp.campCenter.add(14, 0, camp.outpostZ - 2);
		BlockPos oldStore = null;
		for (BlockPos depot : new BlockPos[]{original, forward}) {
			if (depot.equals(forward) && camp.outpostZ == 0) continue;
			if (pos.getY() == depot.getY() && pos.getZ() == depot.getZ() && pos.getX() >= depot.getX() - 3 && pos.getX() <= depot.getX() - 1) { oldStore = depot; break; }
		}
		if (!camp.campBuilt || oldStore == null) return;
		BlockPos stockPos = RailConstruction.supplyStore(world, oldStore);
		if (!(world.getBlockEntity(stockPos) instanceof ChestBlockEntity chest)) {
			player.sendMessage(Text.literal("§cСклад пока недоступен."), true); return;
		}
		if (player.isSneaking() && world.getBlockState(pos).isOf(ModBlocks.SLEEPER_CRATE)) {
			player.openHandledScreen(chest);
			return;
		}
		if (!player.getMainHandStack().isEmpty() || carryingMaterial(player)) {
			player.sendMessage(Text.literal("§eОсвободи руку и отнеси предыдущую деталь: переносить можно по одной."), true);
			return;
		}
		int kind = pos.getX() - oldStore.getX() + 3;
		if (world.getBlockState(pos).isOf(ModBlocks.SUPPLY_CRATE)) {
			double height = hit.getPos().y - pos.getY();
			kind = height < 0.34 ? 0 : height < 0.67 ? 1 : 2;
		}
		Item stock = kind == 0 ? Items.SPRUCE_PLANKS : kind == 1 ? Items.RAIL : Items.IRON_NUGGET;
		Item carried = kind == 0 ? ModItems.CARRY_SLEEPER : kind == 1 ? ModItems.CARRY_RAIL : ModItems.CARRY_NAILS;
		for (int i = 0; i < chest.size(); i++) {
			ItemStack stack = chest.getStack(i);
			if (stack.isOf(stock)) {
				stack.decrement(1);
				chest.markDirty();
				player.setStackInHand(Hand.MAIN_HAND, new ItemStack(carried));
				player.sendMessage(Text.literal("§eВзято: " + new ItemStack(carried).getName().getString() + ". Неси к концу пути."), true);
				world.playSound(null, pos, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.7f, 1.0f);
				return;
			}
		}
		player.sendMessage(Text.literal("§cМатериал закончился. Запасы склада пополняются каждый день."), true);
	}

	private static void upgradeOldWorksite(ServerWorld world, GulagCampState camp) {
		BlockPos c = camp.campCenter;
		// Wait until all worksite chunks are loaded; never load terrain as a side effect.
		for (int dx : new int[]{-21, -13, 6, 9}) for (int dz : new int[]{-3, 2, 5, 17})
			if (!world.getChunkManager().isChunkLoaded((c.getX() + dx) >> 4, (c.getZ() + dz) >> 4)) return;
		for (int z = 2; z <= 17; z++) {
			BlockPos middle = c.add(8, 0, z);
			if (!world.getBlockState(middle).isOf(ModBlocks.RAIL_WORK)) continue;
			for (int part : new int[]{0, 2}) {
				BlockPos side = c.add(7 + part, 0, z);
				if (world.getBlockState(side).isAir() && world.getOtherEntities(null, new Box(side), e -> e.isAlive()).isEmpty())
					world.setBlockState(side, ModBlocks.RAIL_WORK.getDefaultState().with(RailWorkBlock.PART, part), 3);
			}
		}
		BlockPos chestPos = c.add(6, 0, 2);
		if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
			if (chest.getStack(6).isEmpty()) chest.setStack(6, new ItemStack(ModItems.TRACK_HAMMER));
			if (chest.getStack(7).isEmpty()) chest.setStack(7, new ItemStack(ModItems.TRACK_WRENCH));
			chest.markDirty();
		}
		// Restore missing original coal deposits without replacing the player's blocks.
		for (int x = 0; x <= 8; x++) for (int z = 0; z <= 8; z++) {
			int height = 4 - (Math.abs(x - 4) + Math.abs(z - 4)) / 2;
			for (int y = 0; y <= height; y++) if ((x + y + z) % 2 == 0) {
				BlockPos p = c.add(-21 + x, y, -3 + z);
				if (world.getBlockState(p).isAir()) camp.coalRegrowth.putIfAbsent(p, world.getTime() + 300);
			}
		}
		camp.railUpgraded = true;
		camp.markDirty();
	}

	private static void buildBillboardTower(ServerWorld world, BlockPos center) {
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

	private static void issueCampKit(ServerPlayerEntity player) {
		boolean hasPickaxe = player.getInventory().main.stream().anyMatch(stack -> stack.getItem() instanceof PickaxeItem)
				|| player.getOffHandStack().getItem() instanceof PickaxeItem;
		if (!hasPickaxe) player.getInventory().offerOrDrop(new ItemStack(ModItems.GULAG_PICKAXE));

		equipCampClothing(player, EquipmentSlot.HEAD, ModItems.USHANKA_HAT);
		equipCampClothing(player, EquipmentSlot.CHEST, ModItems.PRISON_ROBE);

		int rations = player.getInventory().main.stream().filter(stack -> stack.isOf(ModItems.BALANDA)).mapToInt(ItemStack::getCount).sum();
		if (player.getOffHandStack().isOf(ModItems.BALANDA)) rations += player.getOffHandStack().getCount();
		if (rations < 3) player.getInventory().offerOrDrop(new ItemStack(ModItems.BALANDA, 3 - rations));
		player.sendMessage(Text.literal("§7[ЛАГЕРЬ] §fПроверь личный комплект: кирка, роба, ушанка и три порции баланды."), false);
	}

	private static void equipCampClothing(ServerPlayerEntity player, EquipmentSlot slot, Item clothes) {
		if (!player.getEquippedStack(slot).isEmpty()) return;
		for (ItemStack stack : player.getInventory().main) {
			if (!stack.isOf(clothes)) continue;
			player.equipStack(slot, stack.split(1));
			return;
		}
		if (player.getOffHandStack().isOf(clothes)) {
			player.equipStack(slot, player.getOffHandStack().split(1));
			return;
		}
		player.equipStack(slot, new ItemStack(clothes));
	}

	public static int countLaborDays(ServerPlayerEntity player) {
		int total = 0;
		for (int i = 0; i < player.getInventory().main.size(); i++) {
			ItemStack s = player.getInventory().main.get(i);
			if (s.isOf(ModItems.LABOR_DAY)) total += s.getCount();
		}
		return total;
	}

	public static void creditCampChore(ServerWorld world, ServerPlayerEntity player) {
		IDLE_TICKS.put(player.getUuid(), 0);
		stopGuardPursuit(world, player);
	}

	public static void giveLaborDays(net.minecraft.entity.player.PlayerEntity player, int amount) {
		ItemStack reward = new ItemStack(ModItems.LABOR_DAY, amount);
		if (!player.getInventory().insertStack(reward)) {
			player.dropItem(reward, false);
		}
	}

	private static boolean consumeItems(ServerPlayerEntity player, Item item, int count) {
		int have = 0;
		for (int i = 0; i < player.getInventory().main.size(); i++) {
			ItemStack s = player.getInventory().main.get(i);
			if (s.isOf(item)) have += s.getCount();
		}
		if (have < count) return false;
		int left = count;
		for (int i = 0; i < player.getInventory().main.size() && left > 0; i++) {
			ItemStack s = player.getInventory().main.get(i);
			if (s.isOf(item)) {
				int take = Math.min(left, s.getCount());
				s.decrement(take);
				left -= take;
			}
		}
		return true;
	}

	private static void handleShopBuy(ServerPlayerEntity player, int idx) {
		record ShopEntry(Item item, int price) {}
		ShopEntry[] offers = {
				new ShopEntry(ModItems.BALANDA, 1),
				new ShopEntry(ModItems.CHIFIR, 2),
				new ShopEntry(ModItems.BELOMOR_PACK, 2),
				new ShopEntry(ModItems.CANNED_SPRATS, 3),
				new ShopEntry(ModItems.SOVIET_ICE_CREAM, 3),
				new ShopEntry(ModItems.DOCTOR_SAUSAGE, 4),
				new ShopEntry(ModItems.GULAG_PICKAXE, 4),
				new ShopEntry(ModItems.USHANKA_HAT, 5),
				new ShopEntry(ModItems.PRISON_ROBE, 7),
				new ShopEntry(ModItems.RED_STAR_MEDAL, 12)
		};
		if (idx < 0 || idx >= offers.length) return;
		ShopEntry offer = offers[idx];
		if (consumeItems(player, ModItems.LABOR_DAY, offer.price())) {
			ItemStack bought = new ItemStack(offer.item(), 1);
			if (!player.getInventory().insertStack(bought)) {
				player.dropItem(bought, false);
			}
			player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_VILLAGER_TRADE, SoundCategory.PLAYERS, 1.0f, 1.0f);
			player.sendMessage(Text.literal("§6[Завхоз] §fДержи товар, береги паёк!"), true);
		} else {
			player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.PLAYERS, 1.0f, 0.8f);
			player.sendMessage(Text.literal("§c[Завхоз] §fМало трудодней! Иди копай уголь или клади рельсы!"), true);
		}
		ServerPlayNetworking.send(player, new OpenShopPayload(countLaborDays(player)));
	}

	private static void handleShtefanovQuest(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		GulagCampState camp = GulagCampState.getServerState(player.getServer().getOverworld());
		if (camp.storyStage >= 6 && camp.getQuestStage(player.getUuid()) >= 5) {
			ServerPlayNetworking.send(player, new ShtefanovResultPayload(7, "§aТы выбрался. Береги тех, кто остался."));
			return;
		}
		List<ServerPlayerEntity> group = world.getPlayers().stream()
				.filter(p -> !p.isSpectator() && p.squaredDistanceTo(player) <= 144).toList();
		int stage = camp.storyStage;
		boolean done = switch (stage) {
			case 0 -> takeShared(group, ModItems.LEAFLET, 4, null, 0);
			case 1 -> takeShared(group, Items.COAL, 20, null, 0);
			case 2 -> camp.storyRailWork >= 8;
			case 3 -> takeShared(group, ModItems.BELOMOR_PACK, 2, ModItems.CANNED_SPRATS, 2);
			case 4 -> camp.railFront >= 42;
			case 5 -> takeShared(group, Items.COAL, 16, ModItems.BALANDA, 4);
			default -> false;
		};
		if (stage == 6) {
			for (ServerPlayerEntity member : group) if (camp.getQuestStage(member.getUuid()) < 4) camp.setQuestStage(member.getUuid(), 4);
			ServerPlayNetworking.send(player, new ShtefanovResultPayload(6, "§eПлан готов. Каждый из вас должен уйти за границу холода. Возвращайтесь друг за другом."));
			return;
		}
		if (!done) {
			String message = switch (stage) {
				case 0 -> "§eПринесите вместе четыре листовки. На них можно спрятать схему караула.";
				case 1 -> "§eНужно 20 угля. Пусть один добывает, другой укрепляет забой; сдайте рядом со мной.";
				case 2 -> "§eПомогите бригаде на восьми участках пути: готово " + Math.min(8, camp.storyRailWork) + "/8.";
				case 3 -> "§eНужны две пачки «Беломора» и две банки шпрот. Их можно распределить между собой.";
				case 4 -> "§eПродвиньте железную дорогу к передовой. Сейчас " + Math.max(0, camp.railFront - 18) + "/24 участков.";
				case 5 -> "§eДля побега принесите вместе 16 угля и четыре баланды.";
				default -> "§7Поговорите со мной ещё раз.";
			};
			ServerPlayNetworking.send(player, new ShtefanovResultPayload(stage, message));
			return;
		}
		camp.storyStage = stage + 1;
		if (camp.storyStage == 2) { camp.storyRailWork = 0; camp.storyLastRailZ = -1; }
		camp.markDirty();
		if (camp.storyStage == 6) for (ServerPlayerEntity member : group) if (camp.getQuestStage(member.getUuid()) < 4) camp.setQuestStage(member.getUuid(), 4);
		for (ServerPlayerEntity member : group) {
			giveLaborDays(member, 4);
			member.sendMessage(Text.literal("§b[Штефанов] §fМы сделали ещё один шаг. Только тихо. У каждого +4 трудодня."), false);
		}
		String next = switch (camp.storyStage) {
			case 1 -> "§eСхема готова. Теперь нужен уголь: принесите вместе 20 кусков.";
			case 2 -> "§eТопливо есть. Помогите бригаде на восьми участках — это наш повод быть у края лагеря.";
			case 3 -> "§eПуть отвлёк охрану. Достаньте две пачки «Беломора» и две банки шпрот.";
			case 4 -> "§eДежурный согласен отвернуться. Продвиньте путь к передовой: 24 новых участка.";
			case 5 -> "§eМаршрут известен. Соберите 16 угля и четыре баланды на дорогу.";
			default -> "§eВсё готово. Каждый должен уйти за границу холода; держитесь вместе.";
		};
		for (ServerPlayerEntity member : group) ServerPlayNetworking.send(member, new ShtefanovResultPayload(camp.storyStage, next));
	}

	/** Check the entire contribution before removing anything, then take from nearby players. */
	private static boolean takeShared(List<ServerPlayerEntity> group, Item first, int firstCount, Item second, int secondCount) {
		int a = 0, b = 0;
		for (ServerPlayerEntity player : group) for (ItemStack stack : player.getInventory().main) {
			if (stack.isOf(first)) a += stack.getCount();
			if (second != null && stack.isOf(second)) b += stack.getCount();
		}
		if (a < firstCount || b < secondCount) return false;
		int leftA = firstCount, leftB = secondCount;
		for (ServerPlayerEntity player : group) for (ItemStack stack : player.getInventory().main) {
			if (stack.isOf(first) && leftA > 0) { int n = Math.min(leftA, stack.getCount()); stack.decrement(n); leftA -= n; }
			if (second != null && stack.isOf(second) && leftB > 0) { int n = Math.min(leftB, stack.getCount()); stack.decrement(n); leftB -= n; }
		}
		return true;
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
