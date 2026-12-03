package com.gulagcraft.world;

import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.block.RailWorkBlock;
import com.gulagcraft.entity.CampVendorEntity;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.entity.PrisonerEntity;
import com.gulagcraft.entity.ShtefanovEntity;
import com.gulagcraft.entity.WardenGuardEntity;
import com.gulagcraft.item.ModItems;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.block.enums.BedPart;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;

public class CampBuilder {
	/** Fill the camp once, while respecting existing residents and occupied spaces. */
	public static void expandCrew(ServerWorld world, GulagCampState camp) {
		BlockPos c = camp.campCenter;
		int current = world.getEntitiesByClass(PrisonerEntity.class, new Box(c).expand(34), e -> e.isAlive()).size();
		for (int z = -10; z <= 20 && current < 26; z += 3) for (int x : new int[]{-10, -6, 4, 12, 20}) {
			if (current >= 26) break;
			BlockPos pos = c.add(x, 0, z);
			if (!world.getBlockState(pos).isAir() || !world.getBlockState(pos.up()).isAir()
					|| !world.getBlockState(pos.down()).isSolidBlock(world, pos.down())
					|| !world.getOtherEntities(null, new Box(pos).expand(0.4), e -> e.isAlive()).isEmpty()) continue;
			PrisonerEntity p = ModEntities.PRISONER.create(world);
			if (p != null) { p.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0); world.spawnEntity(p); current++; }
		}
		camp.crewExpanded = true;
		camp.crewPopulationVersion = 2;
		camp.markDirty();
	}
	public static void buildStarterCamp(ServerWorld world, BlockPos center) {
		int cx = center.getX();
		int cy = center.getY();
		int cz = center.getZ();

		// 1. Выравниваем площадку 55x55 и очищаем место
		for (int dx = -27; dx <= 27; dx++) {
			for (int dz = -27; dz <= 27; dz++) {
				// Фундамент на глубину 4 блока
				for (int dy = -4; dy <= -1; dy++) {
					BlockPos p = new BlockPos(cx + dx, cy + dy, cz + dz);
					if (dy == -1) {
						boolean road = Math.abs(dx) <= 2 && dz >= -6;
						world.setBlockState(p, road ? Blocks.GRAVEL.getDefaultState() : Blocks.SNOW_BLOCK.getDefaultState(), 3);
					} else {
						world.setBlockState(p, Blocks.DIRT.getDefaultState(), 3);
					}
				}
				// Очищаем воздух до +14 вверх
				for (int dy = 0; dy <= 14; dy++) {
					world.setBlockState(new BlockPos(cx + dx, cy + dy, cz + dz), Blocks.AIR.getDefaultState(), 3);
				}
			}
		}

		// Дорога за воротами на юг (для проезда техники!)
		for (int dz = 26; dz <= 75; dz++) {
			for (int dx = -3; dx <= 3; dx++) {
				BlockPos roadPos = new BlockPos(cx + dx, cy - 1, cz + dz);
				world.setBlockState(roadPos, (Math.abs(dx) <= 2) ? Blocks.GRAVEL.getDefaultState() : Blocks.COBBLESTONE.getDefaultState(), 3);
				for (int dy = 0; dy <= 8; dy++) {
					world.setBlockState(new BlockPos(cx + dx, cy + dy, cz + dz), Blocks.AIR.getDefaultState(), 3);
				}
			}
		}

		// Открытая граница: редкие столбы отмечают край обжитой территории.
		for (int i = -21; i <= 21; i += 7) {
			for (BlockPos post : new BlockPos[]{new BlockPos(cx + i, cy, cz - 25), new BlockPos(cx - 25, cy, cz + i), new BlockPos(cx + 25, cy, cz + i)}) {
				world.setBlockState(post, Blocks.STRIPPED_SPRUCE_LOG.getDefaultState(), 3);
				world.setBlockState(post.up(), Blocks.SPRUCE_FENCE.getDefaultState(), 3);
			}
		}

		// Арка ворот на юге
		for (int dy = 0; dy <= 5; dy++) {
			world.setBlockState(new BlockPos(cx - 4, cy + dy, cz + 25), Blocks.STONE_BRICKS.getDefaultState(), 3);
			world.setBlockState(new BlockPos(cx + 4, cy + dy, cz + 25), Blocks.STONE_BRICKS.getDefaultState(), 3);
		}
		for (int dx = -3; dx <= 3; dx++) {
			world.setBlockState(new BlockPos(cx + dx, cy + 5, cz + 25), Blocks.STONE_BRICKS.getDefaultState(), 3);
			world.setBlockState(new BlockPos(cx + dx, cy + 4, cz + 25), Blocks.IRON_BARS.getDefaultState(), 3);
		}
		placeSign(world, new BlockPos(cx, cy + 4, cz + 24), "§cИТЛ «ВОРКУТА-1»", "§fТРУД ОСВОБОЖДАЕТ", "§7НОРМА: 200%", "§4ВЫХОД ЗАПРЕЩЁН");

		// 4 угловые сторожевые вышки с прожекторами и громкоговорителями
		int[][] corners = {{-24, -24}, {24, -24}, {-24, 24}, {24, 24}};
		for (int[] c : corners) {
			buildWatchtower(world, new BlockPos(cx + c[0], cy, cz + c[1]));
		}

		// 3. Ущербная общая спальная комната (Барак №4, северо-запад)
		buildBarracks(world, new BlockPos(cx - 21, cy, cz - 21));

		// 4. Магазин и столовая Завхоза (северо-восток)
		buildShop(world, new BlockPos(cx + 9, cy, cz - 21));

		// 5. Рабочая зона 1: Угольный забой (запад)
		buildCoalMine(world, new BlockPos(cx - 21, cy, cz - 3));
		world.setBlockState(center.add(-12, 0, 3), ModBlocks.MINE_SUPPORT.getDefaultState(), 3);
		world.setBlockState(center.add(-11, 0, 6), Blocks.BARREL.getDefaultState(), 3);
		placeSign(world, center.add(-11, 1, 6), "§8ПРИЁМ УГЛЯ", "8 УГЛЯ В РУКЕ", "ПКМ ПО БОЧКЕ", "+5 ТРУДОДНЕЙ");

		// 6. Рабочая зона 2: Строительство железной дороги (восток)
		buildRailwaySite(world, new BlockPos(cx + 7, cy, cz + 2));
		buildYardDetails(world, center);
		buildWinterYard(world, center);

		// 7. Центр двора: Бюст Вождя, Громкоговоритель и подпольное Казино
		world.setBlockState(new BlockPos(cx, cy, cz - 2), Blocks.STONE_BRICKS.getDefaultState(), 3);
		world.setBlockState(new BlockPos(cx, cy + 1, cz - 2), ModBlocks.MONUMENT_BLOCK.getDefaultState(), 3);
		world.setBlockState(new BlockPos(cx + 2, cy, cz - 2), ModBlocks.PROPAGANDA_SPEAKER.getDefaultState(), 3);
		world.setBlockState(new BlockPos(cx - 2, cy, cz - 2), ModBlocks.GULAG_CASINO.getDefaultState(), 3);

		// 8. Спавним NPC: Завхоза, Штефанова среди рабочих, 4 рабочих и 3 огромных Надзирателя
		CampVendorEntity vendor = ModEntities.CAMP_VENDOR.create(world);
		if (vendor != null) {
			vendor.refreshPositionAndAngles(cx + 14.5, cy + 1.0, cz - 16.5, 0, 0);
			world.spawnEntity(vendor);
		}

		ShtefanovEntity shtefanov = ModEntities.SHTEFANOV.create(world);
		if (shtefanov != null) {
			shtefanov.refreshPositionAndAngles(cx - 12.5, cy + 1.0, cz - 9.5, 0, 0);
			world.spawnEntity(shtefanov);
		}

		double[][] workerSpawns = {{-14, -8}, {-12, 6}, {10, 4}, {14, 10}};
		for (double[] ws : workerSpawns) {
			PrisonerEntity p = ModEntities.PRISONER.create(world);
			if (p != null) {
				p.refreshPositionAndAngles(cx + ws[0], cy + 1.0, cz + ws[1], 0, 0);
				world.spawnEntity(p);
			}
		}

		double[][] guardSpawns = {{0, 6}, {-8, 12}, {8, -8}};
		for (double[] gs : guardSpawns) {
			WardenGuardEntity g = ModEntities.WARDEN_GUARD.create(world);
			if (g != null) {
				g.refreshPositionAndAngles(cx + gs[0], cy + 1.0, cz + gs[1], 0, 0);
				world.spawnEntity(g);
			}
		}
	}

	private static void buildWallSegment(ServerWorld world, BlockPos base) {
		world.setBlockState(base, Blocks.STONE_BRICKS.getDefaultState(), 3);
		world.setBlockState(base.up(1), Blocks.COBBLESTONE.getDefaultState(), 3);
		world.setBlockState(base.up(2), Blocks.STONE_BRICKS.getDefaultState(), 3);
		world.setBlockState(base.up(3), Blocks.IRON_BARS.getDefaultState(), 3);
		world.setBlockState(base.up(4), ModBlocks.BARBED_WIRE.getDefaultState(), 3);
	}

	private static void buildWatchtower(ServerWorld world, BlockPos base) {
		for (int dy = 0; dy < 7; dy++) {
			world.setBlockState(base.up(dy), Blocks.SPRUCE_FENCE.getDefaultState(), 3);
		}
		for (int ox = -1; ox <= 1; ox++) {
			for (int oz = -1; oz <= 1; oz++) {
				world.setBlockState(base.add(ox, 7, oz), Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
				world.setBlockState(base.add(ox, 10, oz), Blocks.DARK_OAK_SLAB.getDefaultState(), 3);
			}
		}
		world.setBlockState(base.add(0, 8, 0), Blocks.GLOWSTONE.getDefaultState(), 3);
		world.setBlockState(base.add(1, 8, 1), ModBlocks.PROPAGANDA_SPEAKER.getDefaultState(), 3);
		for (int x : new int[]{-1, 1}) for (int z : new int[]{-1, 1}) {
			for (int y = 8; y < 10; y++) {
				if (x == 1 && z == 1 && y == 8) continue;
				world.setBlockState(base.add(x, y, z), Blocks.SPRUCE_FENCE.getDefaultState(), 3);
			}
		}
		world.setBlockState(base.add(0, 8, -1), Blocks.LANTERN.getDefaultState(), 3);
	}

	private static void buildBarracks(ServerWorld world, BlockPos origin) {
		// Ущербный барак 13x9, высота 4
		for (int dx = 0; dx <= 12; dx++) {
			for (int dz = 0; dz <= 8; dz++) {
				world.setBlockState(origin.add(dx, -1, dz), Blocks.COBBLESTONE.getDefaultState(), 3);
				world.setBlockState(origin.add(dx, 4, dz), (dx + dz) % 5 == 0 ? Blocks.CRACKED_STONE_BRICKS.getDefaultState() : Blocks.DARK_OAK_PLANKS.getDefaultState(), 3);
				boolean edge = (dx == 0 || dx == 12 || dz == 0 || dz == 8);
				if (edge) {
					for (int dy = 0; dy <= 3; dy++) {
						if (dz == 8 && (dx == 6) && dy <= 1) continue; // проход
						if (dy == 1 && (dx == 3 || dx == 9) && (dz == 0 || dz == 8)) {
							world.setBlockState(origin.add(dx, dy, dz), Blocks.IRON_BARS.getDefaultState(), 3);
						} else {
							world.setBlockState(origin.add(dx, dy, dz), (dy == 0) ? Blocks.COBBLESTONE.getDefaultState() : Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
						}
					}
				}
			}
		}
		// Паутина и тусклый красный факел внутри
		world.setBlockState(origin.add(1, 3, 1), Blocks.COBWEB.getDefaultState(), 3);
		world.setBlockState(origin.add(11, 3, 1), Blocks.COBWEB.getDefaultState(), 3);
		world.setBlockState(origin.add(6, 2, 1), Blocks.REDSTONE_TORCH.getDefaultState(), 3);
		world.setBlockState(origin.add(3, 2, 4), Blocks.TORCH.getDefaultState(), 3);
		world.setBlockState(origin.add(9, 2, 4), Blocks.TORCH.getDefaultState(), 3);

		// Жёсткие общие нары (6 кроватей в два ряда)
		for (int bx : new int[]{2, 4, 8, 10}) {
			placeBed(world, origin.add(bx, 0, 2), Direction.NORTH);
			placeBed(world, origin.add(bx, 0, 6), Direction.SOUTH);
		}
		world.setBlockState(origin.add(6, 0, 1), Blocks.CAULDRON.getDefaultState(), 3);
		world.setBlockState(origin.add(7, 0, 1), Blocks.CRAFTING_TABLE.getDefaultState(), 3);
		// Structural posts and sparse communal belongings.
		for (int x : new int[]{1, 11}) for (int z : new int[]{1, 4, 7})
			for (int y = 0; y <= 3; y++) world.setBlockState(origin.add(x, y, z), Blocks.STRIPPED_SPRUCE_LOG.getDefaultState(), 3);
		world.setBlockState(origin.add(6, 0, 3), Blocks.BARREL.getDefaultState(), 3);
		world.setBlockState(origin.add(6, 0, 5), Blocks.SPRUCE_SLAB.getDefaultState(), 3);

		// Сундук с начальным инвентарём каторжника
		BlockPos chestPos = origin.add(5, 0, 1);
		world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 3);
		if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
			chest.setStack(0, new ItemStack(ModItems.GULAG_PICKAXE, 1));
			chest.setStack(1, new ItemStack(ModItems.PRISON_ROBE, 1));
			chest.setStack(2, new ItemStack(ModItems.USHANKA_HAT, 1));
			chest.setStack(3, new ItemStack(ModItems.BALANDA, 3));
			chest.setStack(4, new ItemStack(Items.RAIL, 16));
			chest.markDirty();
		}

		placeSign(world, origin.add(6, 2, 9), "§4БАРАК №4", "§7ОБЩАЯ СПАЛЬНЯ", "ОТБОЙ В 22:30", "ШУМ ЗАПРЕЩЁН");
	}

	private static void buildShop(ServerWorld world, BlockPos origin) {
		for (int dx = 0; dx <= 10; dx++) {
			for (int dz = 0; dz <= 8; dz++) {
				world.setBlockState(origin.add(dx, -1, dz), Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
				world.setBlockState(origin.add(dx, 4, dz), Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
				boolean edge = (dx == 0 || dx == 10 || dz == 0 || dz == 8);
				if (edge) {
					for (int dy = 0; dy <= 3; dy++) {
						if (dz == 8 && (dx >= 4 && dx <= 6) && dy <= 2) continue;
						world.setBlockState(origin.add(dx, dy, dz), Blocks.OAK_PLANKS.getDefaultState(), 3);
					}
				}
			}
		}
		// Прилавок
		for (int dx = 2; dx <= 8; dx++) {
			world.setBlockState(origin.add(dx, 0, 5), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
		}
		world.setBlockState(origin.add(2, 0, 2), Blocks.BARREL.getDefaultState(), 3);
		world.setBlockState(origin.add(8, 0, 2), Blocks.BARREL.getDefaultState(), 3);
		world.setBlockState(origin.add(5, 3, 4), Blocks.LANTERN.getDefaultState(), 3);
		placeSign(world, origin.add(5, 2, 9), "§6ЛАВКА ЗАВХОЗА", "§fЕДА И СНАРЯГА", "ЗА ТРУДОДНИ!", "ОБМАНА НЕТ");
	}

	private static void buildCoalMine(ServerWorld world, BlockPos origin) {
		// Угольная скала 9x9 высотой 5 блоков
		for (int dx = 0; dx <= 8; dx++) {
			for (int dz = 0; dz <= 8; dz++) {
				int maxH = 4 - (Math.abs(dx - 4) + Math.abs(dz - 4)) / 2;
				for (int dy = 0; dy <= maxH; dy++) {
					BlockState s = ((dx + dy + dz) % 2 == 0) ? Blocks.COAL_ORE.getDefaultState() : Blocks.STONE.getDefaultState();
					world.setBlockState(origin.add(dx, dy, dz), s, 3);
				}
			}
		}
		world.setBlockState(origin.add(4, 3, 9), Blocks.TORCH.getDefaultState(), 3);
		placeSign(world, origin.add(4, 0, 9), "§8УГОЛЬНЫЙ ЗАБОЙ", "§fКОПАЙ УГОЛЬ!", "+1 ТРУДОДЕНЬ", "ЗА БЛОК В СМЕНУ");
	}

	private static void buildRailwaySite(ServerWorld world, BlockPos origin) {
		// Полоса железной дороги длиной 16 блоков
		for (int dz = 0; dz <= 15; dz++) {
			for (int dx = 0; dx <= 2; dx++) {
				world.setBlockState(origin.add(dx, -1, dz), Blocks.GRAVEL.getDefaultState(), 3);
			}
			if (dz % 2 == 0) {
				world.setBlockState(origin.add(1, -1, dz), Blocks.DARK_OAK_PLANKS.getDefaultState(), 3);
			}
			for (int part = 0; part < 3; part++) {
				world.setBlockState(origin.add(part, 0, dz), ModBlocks.RAIL_WORK.getDefaultState().with(RailWorkBlock.PART, part).with(RailWorkBlock.STEP, 5), 3);
			}
		}
		BlockPos railChest = origin.add(-1, -2, 0);
		world.setBlockState(railChest, Blocks.CHEST.getDefaultState(), 3);
		world.setBlockState(origin.add(-4, 0, 0), ModBlocks.SLEEPER_CRATE.getDefaultState(), 3);
		world.setBlockState(origin.add(-3, 0, 0), ModBlocks.RAIL_CRATE.getDefaultState(), 3);
		world.setBlockState(origin.add(-2, 0, 0), ModBlocks.FASTENER_CRATE.getDefaultState(), 3);
		placeSign(world, origin.add(-4, 1, 0), "§eШПАЛЫ", "ПКМ: ВЗЯТЬ", "SHIFT+ПКМ:", "ИНСТРУМЕНТЫ");
		placeSign(world, origin.add(-3, 1, 0), "§eРЕЛЬСЫ", "ПКМ: ВЗЯТЬ", "ПО ОДНОМУ", "");
		placeSign(world, origin.add(-2, 1, 0), "§eКРЕПЛЕНИЯ", "ПКМ: ВЗЯТЬ", "ДЛЯ ПУТИ", "");
		if (world.getBlockEntity(railChest) instanceof ChestBlockEntity chest) {
			chest.setStack(0, new ItemStack(Items.IRON_PICKAXE));
			chest.setStack(1, new ItemStack(ModItems.TRACK_HAMMER));
			chest.setStack(2, new ItemStack(Items.BREAD, 2));
			chest.setStack(3, new ItemStack(ModItems.TRACK_WRENCH));
			chest.setStack(4, new ItemStack(Items.SPRUCE_PLANKS, 32));
			chest.setStack(5, new ItemStack(Items.RAIL, 32));
			chest.setStack(6, new ItemStack(Items.IRON_NUGGET, 32));
			chest.markDirty();
		}
		placeSign(world, origin.add(3, 0, 0), "§eЖЕЛЕЗНАЯ ДОРОГА", "ТРИ ЯЩИКА СЛЕВА", "ШПАЛЫ / РЕЛЬСЫ / ГВОЗДИ", "ВЗЯТЬ ПКМ ПУСТОЙ РУКОЙ");
	}

	private static void buildYardDetails(ServerWorld world, BlockPos c) {
		// Covered workbench and stores: open-front structures instead of sealed boxes.
		for (int[] site : new int[][]{{-20, 13}, {15, 13}}) {
			for (int x = 0; x <= 6; x++) for (int z = 0; z <= 5; z++) {
				world.setBlockState(c.add(site[0] + x, -1, site[1] + z), Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
				world.setBlockState(c.add(site[0] + x, 4, site[1] + z), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
				if (z == 0) for (int y = 0; y < 4; y++) world.setBlockState(c.add(site[0] + x, y, site[1]), Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
			}
			for (int x : new int[]{0, 6}) for (int z : new int[]{0, 5}) for (int y = 0; y < 4; y++)
				world.setBlockState(c.add(site[0] + x, y, site[1] + z), Blocks.SPRUCE_LOG.getDefaultState(), 3);
			world.setBlockState(c.add(site[0] + 1, 0, site[1] + 1), Blocks.BARREL.getDefaultState(), 3);
			world.setBlockState(c.add(site[0] + 3, 0, site[1] + 1), Blocks.CRAFTING_TABLE.getDefaultState(), 3);
			world.setBlockState(c.add(site[0] + 5, 0, site[1] + 1), Blocks.CAMPFIRE.getDefaultState(), 3);
			world.setBlockState(c.add(site[0] + 3, 3, site[1] + 3), Blocks.LANTERN.getDefaultState(), 3);
		}
		// The barracks has a pitched timber roof and a chimney visible from the yard.
		for (int x = -22; x <= -8; x++) for (int z = -22; z <= -12; z++) {
			int rise = Math.max(0, 3 - Math.abs(z + 17) / 2);
			world.setBlockState(c.add(x, 4 + rise, z), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
		}
		for (int y = 4; y <= 8; y++) world.setBlockState(c.add(-12, y, -20), Blocks.COBBLESTONE.getDefaultState(), 3);
		for (int x = -7; x <= 6; x++) for (int z = -9; z <= -7; z++)
			world.setBlockState(c.add(x, -1, z), Blocks.GRAVEL.getDefaultState(), 3);
		// A pitched shop roof and service area give each building a silhouette.
		for (int x = 8; x <= 20; x++) for (int z = -22; z <= -12; z++) {
			int rise = Math.max(0, 2 - Math.abs(z + 17) / 2);
			world.setBlockState(c.add(x, 4 + rise, z), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
		}
		for (int x : new int[]{-5, 5}) {
			world.setBlockState(c.add(x, 0, -11), Blocks.SPRUCE_FENCE.getDefaultState(), 3);
			world.setBlockState(c.add(x, 1, -11), Blocks.LANTERN.getDefaultState(), 3);
		}
		world.setBlockState(c.add(-5, 0, 9), Blocks.BARREL.getDefaultState(), 3);
		world.setBlockState(c.add(-4, 0, 9), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
		world.setBlockState(c.add(-3, 0, 9), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
		world.setBlockState(c.add(4, 0, -11), Blocks.CAULDRON.getDefaultState(), 3);
	}

	private static void buildWinterYard(ServerWorld world, BlockPos c) {
		// The rail, entrances and main path stay clear; edges carry irregular snow and shallow pits.
		for (int[] d : new int[][]{{-9,2},{-7,3},{-8,5},{-5,16},{-3,17},{3,17},{12,19},{17,8},{19,9},{-19,10}}) {
			BlockPos p = c.add(d[0], 0, d[1]);
			if (world.getBlockState(p).isAir()) world.setBlockState(p, Blocks.SNOW.getDefaultState().with(net.minecraft.block.SnowBlock.LAYERS, 2 + Math.floorMod(d[0] + d[1], 4)), 3);
		}
		for (int[] d : new int[][]{{-7,11},{-4,19},{3,14},{12,21},{19,5}}) {
			BlockPos p = c.add(d[0], -1, d[1]);
			if (world.getBlockState(p.up()).isAir()) {
				world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
				world.setBlockState(p.down(), Blocks.COARSE_DIRT.getDefaultState(), 3);
			}
		}
		// Flags and simple red-and-gold wall emblems, kept clear of doors and pathfinding.
		for (int x : new int[]{-6, 6}) {
			for (int y = 0; y < 5; y++) world.setBlockState(c.add(x, y, 1), Blocks.SPRUCE_FENCE.getDefaultState(), 3);
			world.setBlockState(c.add(x + (x < 0 ? -1 : 1), 4, 1), Blocks.RED_WOOL.getDefaultState(), 3);
			world.setBlockState(c.add(x + (x < 0 ? -1 : 1), 3, 1), Blocks.RED_WOOL.getDefaultState(), 3);
		}
		for (int x = 12; x <= 16; x++) for (int y = 1; y <= 3; y++)
			world.setBlockState(c.add(x, y, -21), x == 14 && y == 2 ? Blocks.YELLOW_TERRACOTTA.getDefaultState() : Blocks.RED_WOOL.getDefaultState(), 3);
	}

	private static void placeBed(ServerWorld world, BlockPos footPos, Direction facing) {
		BlockState foot = Blocks.GRAY_BED.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.FOOT);
		BlockState head = Blocks.GRAY_BED.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.HEAD);
		world.setBlockState(footPos, foot, 3);
		world.setBlockState(footPos.offset(facing), head, 3);
	}

	private static void placeSign(ServerWorld world, BlockPos pos, String l0, String l1, String l2, String l3) {
		BlockState state = Blocks.OAK_SIGN.getDefaultState();
		world.setBlockState(pos, state, 3);
		if (world.getBlockEntity(pos) instanceof SignBlockEntity sign) {
			SignText txt = new SignText()
					.withMessage(0, Text.literal(l0))
					.withMessage(1, Text.literal(l1))
					.withMessage(2, Text.literal(l2))
					.withMessage(3, Text.literal(l3));
			sign.setText(txt, true);
			sign.markDirty();
			world.updateListeners(pos, state, state, 3);
		}
	}
}
