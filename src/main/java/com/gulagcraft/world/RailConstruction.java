package com.gulagcraft.world;

import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.block.RailWorkBlock;
import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.item.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BedBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

/** A persisted, one-section-at-a-time railway; never overwrite player structures. */
public final class RailConstruction {
	private RailConstruction() { }

	public static void tick(ServerWorld world, GulagCampState camp) {
		BlockPos c = camp.campCenter;
		extendApproach(world, camp);
		openMine(world, camp);
		BlockPos coalBarrel = c.add(-11, 0, 6);
		BlockPos support = c.add(-12, 0, 3);
		if (loaded(world, support) && world.getBlockState(support).isReplaceable()
				&& world.getOtherEntities(null, new Box(support), e -> e.isAlive()).isEmpty())
			world.setBlockState(support, ModBlocks.MINE_SUPPORT.getDefaultState(), 3);
		if (loaded(world, coalBarrel) && world.getBlockState(coalBarrel).isReplaceable()
				&& world.getOtherEntities(null, new Box(coalBarrel), e -> e.isAlive()).isEmpty())
			world.setBlockState(coalBarrel, Blocks.BARREL.getDefaultState(), 3);
		if ((!camp.constructionReady && !loaded(world, c.add(7, 0, 2))) || !loaded(world, c.add(9, 0, camp.railFront))) return;
		if (!camp.constructionReady) {
			// Existing workstations are completed track when upgrading an older world.
			for (int z = 2; z < 18; z++) for (int part = 0; part < 3; part++) {
				BlockPos p = c.add(7 + part, 0, z);
				BlockState state = world.getBlockState(p);
				if (state.isOf(ModBlocks.RAIL_WORK)) world.setBlockState(p, state.with(RailWorkBlock.STEP, 5), 3);
			}
			camp.constructionReady = true;
			camp.markDirty();
		}
		if (camp.railSchema < 1) {
			BlockPos section = c.add(7, 0, camp.railFront);
			for (int part = 0; part < 3; part++) {
				BlockPos p = section.add(part, 0, 0);
				if (!loaded(world, p)) return;
				BlockState state = world.getBlockState(p);
				if (state.isOf(ModBlocks.RAIL_WORK)) {
					int old = state.get(RailWorkBlock.STEP);
					int converted = old == 2 || old == 3 ? old + 1 : old == 4 ? 5 : old;
					world.setBlockState(p, state.with(RailWorkBlock.STEP, converted), 3);
				}
			}
			camp.railSchema = 1;
			camp.markDirty();
		}
		migrateDepot(world, c.add(6, 0, 2));
		if (camp.outpostZ > 0) migrateDepot(world, c.add(14, 0, camp.outpostZ - 2));
		BlockPos originStore = supplyStore(world, c.add(6, 0, 2));
		if (!camp.nailSuppliesSeeded && loaded(world, originStore) && world.getBlockEntity(originStore) instanceof ChestBlockEntity chest) {
			refill(chest, Items.IRON_NUGGET);
			chest.markDirty();
			camp.nailSuppliesSeeded = true;
			camp.markDirty();
		}
		ensureCrates(world, c.add(6, 0, 2));
		if (camp.outpostZ > 0) ensureCrates(world, c.add(14, 0, camp.outpostZ - 2));
		for (int z = camp.railFront; z <= camp.railFront + 12; z++)
			for (int x = 7; x <= 9; x++) grade(world, c.add(x, 0, z));
		ensureFront(world, camp);
		if (camp.railFront >= 42 && camp.railFront - Math.max(18, camp.outpostZ) >= 24) buildOutpost(world, camp);
		if (camp.outpostZ > 0 && camp.guardedOutpostZ != camp.outpostZ) ensureOutpostGuard(world, camp);
		long day = world.getTime() / 24000L;
		if (day > camp.lastSupplyDay) {
			BlockPos store = supplyStore(world, camp.outpostZ == 0 ? c.add(6, 0, 2) : c.add(14, 0, camp.outpostZ - 2));
			if (loaded(world, store) && world.getBlockEntity(store) instanceof ChestBlockEntity chest) {
				refill(chest, Items.SPRUCE_PLANKS);
				refill(chest, Items.RAIL);
				refill(chest, Items.IRON_NUGGET);
				chest.markDirty();
				camp.lastSupplyDay = day;
				camp.markDirty();
			}
		}
	}

	private static void extendApproach(ServerWorld world, GulagCampState camp) {
		for (int n = 0; n < 16 && camp.approachBuilt < 384; n++) {
			int z = 1 - camp.approachBuilt;
			BlockPos start = camp.campCenter.add(7, 0, z);
			if (!loaded(world, start) || !loaded(world, start.east(2))) return;
			for (int part = 0; part < 3; part++) {
				BlockPos p = start.east(part);
				if (part == 2 && z >= -21 && z <= -13 && world.getBlockState(p).isOf(Blocks.OAK_PLANKS)
						&& (world.getBlockState(p.east()).isAir() || world.getBlockState(p.east()).isOf(Blocks.OAK_PLANKS))) {
					world.setBlockState(p.east(), Blocks.OAK_PLANKS.getDefaultState(), 3);
					world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
				}
				if (z == -25 && part == 0 && world.getBlockState(p).isOf(Blocks.STRIPPED_SPRUCE_LOG)
						&& world.getBlockState(p.up()).isOf(Blocks.SPRUCE_FENCE)) {
					world.setBlockState(p.up(), Blocks.AIR.getDefaultState(), 3);
					world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
				}
				grade(world, p);
				if (world.getBlockState(p).isReplaceable())
					world.setBlockState(p, ModBlocks.RAIL_WORK.getDefaultState().with(RailWorkBlock.PART, part).with(RailWorkBlock.STEP, 5), 3);
			}
			camp.approachBuilt++;
			camp.markDirty();
		}
	}

	private static boolean earth(BlockState state) {
		return state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.STONE)
				|| state.isOf(Blocks.SNOW_BLOCK) || state.isOf(Blocks.GRAVEL) || state.isOf(Blocks.PODZOL);
	}

	private static void grade(ServerWorld world, BlockPos p) {
		if (!loaded(world, p)) return;
		for (int y = 0; y <= 2; y++) {
			BlockPos cut = p.up(y);
			if (earth(world.getBlockState(cut)) || world.getBlockState(cut).isOf(Blocks.SNOW))
				world.setBlockState(cut, Blocks.AIR.getDefaultState(), 3);
		}
		for (int depth = 1; depth <= 12; depth++) {
			BlockPos fill = p.down(depth);
			BlockState ground = world.getBlockState(fill);
			if (depth == 1 && earth(ground) && !ground.isOf(Blocks.GRAVEL)) world.setBlockState(fill, Blocks.GRAVEL.getDefaultState(), 3);
			if (!ground.isReplaceable()) break;
			world.setBlockState(fill, Blocks.GRAVEL.getDefaultState(), 3);
		}
	}

	private static void openMine(ServerWorld world, GulagCampState camp) {
		if (camp.mineOpened) return;
		BlockPos c = camp.campCenter;
		for (int x : new int[]{-19,-15}) for (int z : new int[]{-1,5}) if (!loaded(world,c.add(x,0,z))) return;
		for (int z = -1; z <= 5; z++) for (int x = -19; x <= -15; x++) for (int y = 0; y <= 3; y++) {
			BlockPos p = c.add(x,y,z);
			BlockState old = world.getBlockState(p);
			if (!old.isAir() && !old.isOf(Blocks.SNOW) && !old.isOf(Blocks.COAL_ORE) && !old.isOf(Blocks.STONE)) continue;
			boolean frame = z == 5 || z == 2 || z == -1;
			BlockState next = Blocks.AIR.getDefaultState();
			if (frame && (x == -19 || x == -15 || y == 3)) next = Blocks.STRIPPED_SPRUCE_LOG.getDefaultState();
			else if (y == 3) next = Blocks.SPRUCE_PLANKS.getDefaultState();
			else if (x == -19 || x == -15 || z == -1) next = Blocks.COAL_ORE.getDefaultState();
			camp.coalRegrowth.remove(p);
			world.setBlockState(p,next,3);
		}
		BlockPos lamp = c.add(-17,2,2);
		if (world.getBlockState(lamp).isAir()) world.setBlockState(lamp,Blocks.LANTERN.getDefaultState().with(net.minecraft.block.LanternBlock.HANGING,true),3);
		BlockPos board = c.add(-19,0,6);
		if (world.getBlockState(board).isReplaceable())
			CampBuilder.placeSign(world, board, "ЗАБОЙ № 4", "Кирка — жила", "Молоток — рама", "8 угля — в бочку");
		camp.mineOpened = true;
		camp.markDirty();
	}

	public static BlockPos supplyStore(ServerWorld world, BlockPos oldPosition) {
		return world.getBlockEntity(oldPosition.down(2)) instanceof ChestBlockEntity ? oldPosition.down(2) : oldPosition;
	}

	private static void migrateDepot(ServerWorld world, BlockPos oldPosition) {
		if (!loaded(world, oldPosition) || world.getBlockEntity(oldPosition.down(2)) instanceof ChestBlockEntity) return;
		if (!(world.getBlockEntity(oldPosition) instanceof ChestBlockEntity source)) return;
		BlockPos underground = oldPosition.down(2);
		BlockState ground = world.getBlockState(underground);
		if (!(ground.isAir() || ground.isOf(Blocks.DIRT) || ground.isOf(Blocks.STONE) || ground.isOf(Blocks.SNOW_BLOCK) || ground.isOf(Blocks.GRAVEL))) return;
		world.setBlockState(underground, Blocks.CHEST.getDefaultState(), 3);
		if (!(world.getBlockEntity(underground) instanceof ChestBlockEntity destination)) return;
		for (int i = 0; i < source.size(); i++) { destination.setStack(i, source.getStack(i).copy()); source.setStack(i, ItemStack.EMPTY); }
		destination.markDirty(); source.markDirty();
		world.setBlockState(oldPosition, Blocks.AIR.getDefaultState(), 3);
	}

	private static void ensureCrates(ServerWorld world, BlockPos oldStore) {
		if (!(world.getBlockEntity(supplyStore(world, oldStore)) instanceof ChestBlockEntity)) return;
		net.minecraft.block.Block[] crates = {ModBlocks.SLEEPER_CRATE, ModBlocks.RAIL_CRATE, ModBlocks.FASTENER_CRATE};
		for (int i = 0; i < 3; i++) {
			BlockPos pos = oldStore.add(i - 3, 0, 0);
			if (!loaded(world, pos)) continue;
			BlockState state = world.getBlockState(pos);
			if ((state.isAir() || state.isOf(Blocks.SNOW) || state.isOf(ModBlocks.SUPPLY_CRATE)) && world.getOtherEntities(null, new Box(pos), e -> e.isAlive()).isEmpty())
				world.setBlockState(pos, crates[i].getDefaultState(), 3);
		}
	}

	private static boolean loaded(ServerWorld world, BlockPos p) {
		return world.getChunkManager().isChunkLoaded(p.getX() >> 4, p.getZ() >> 4);
	}

	private static void ensureOutpostGuard(ServerWorld world, GulagCampState camp) {
		BlockPos pos = camp.campCenter.add(11, 0, camp.outpostZ + 4);
		if (!loaded(world, pos) || !canSupport(world, pos.down())) return;
		for (int y = 0; y < 6; y++) if (!world.getBlockState(pos.up(y)).isAir() && !world.getBlockState(pos.up(y)).isOf(Blocks.SNOW)) return;
		if (!world.getOtherEntities(null, new Box(pos).expand(1.0), e -> e.isAlive()).isEmpty()) return;
		if (!world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) world.setBlockState(pos.down(), Blocks.GRAVEL.getDefaultState(), 3);
		if (world.getBlockState(pos).isOf(Blocks.SNOW)) world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
		var guard = ModEntities.WARDEN_GUARD.create(world);
		if (guard == null) return;
		guard.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
		if (world.spawnEntity(guard)) { camp.guardedOutpostZ = camp.outpostZ; camp.markDirty(); }
	}

	private static void ensureFront(ServerWorld world, GulagCampState camp) {
		BlockPos start = camp.campCenter.add(7, 0, camp.railFront);
		for (int i = 0; i < 3; i++) if (!loaded(world, start.add(i, 0, 0))) return;
		int step = 0;
		for (int i : new int[]{1, 0, 2}) {
			BlockState candidate = world.getBlockState(start.add(i, 0, 0));
			if (candidate.isOf(ModBlocks.RAIL_WORK)) { step = candidate.get(RailWorkBlock.STEP); break; }
		}
		for (int i = 0; i < 3; i++) {
			BlockPos p = start.add(i, 0, 0);
			if (!loaded(world, p)) return;
			BlockState state = world.getBlockState(p);
			if (!state.isAir() && !state.isOf(Blocks.SNOW) && !state.isOf(Blocks.SNOW_BLOCK) && !state.isOf(ModBlocks.RAIL_WORK)) {
				warn(world, start, "§eБригада не может продолжить путь: убери препятствие перед рельсами."); return;
			}
			if (!canSupport(world, p.down())) {
				warn(world, start, "§eПодготовь основание под следующий участок пути."); return;
			}
			// The marker is a low, non-suffocating shape. Workers or dropped items
			// standing on the next section must not block construction indefinitely.
		}
		for (int i = 0; i < 3; i++) {
			BlockPos p = start.add(i, 0, 0);
			if (!world.getBlockState(p.down()).isSolidBlock(world, p.down())) world.setBlockState(p.down(), Blocks.GRAVEL.getDefaultState(), 3);
			BlockState current = world.getBlockState(p);
			BlockState wanted = ModBlocks.RAIL_WORK.getDefaultState().with(RailWorkBlock.PART, i).with(RailWorkBlock.STEP, step);
			if (!current.equals(wanted)) world.setBlockState(p, wanted, 3);
		}
	}

	private static void warn(ServerWorld world, BlockPos pos, String message) {
		if (world.getTime() % 200 != 0) return;
		for (var player : world.getPlayers()) if (player.getBlockPos().isWithinDistance(pos, 12))
			player.sendMessage(Text.literal(message), true);
	}

	private static boolean canSupport(ServerWorld world, BlockPos ground) {
		if (world.getBlockState(ground).isSolidBlock(world, ground)) return true;
		if (!world.getBlockState(ground).isAir() && !world.getBlockState(ground).isOf(Blocks.SNOW)) return false;
		for (int depth = 1; depth <= 4; depth++) if (world.getBlockState(ground.down(depth)).isSolidBlock(world, ground.down(depth))) return true;
		return false;
	}

	private static void refill(ChestBlockEntity chest, Item item) {
		int have = 0;
		for (int i = 0; i < chest.size(); i++) if (chest.getStack(i).isOf(item)) have += chest.getStack(i).getCount();
		int add = Math.min(16, Math.max(0, 32 - have));
		for (int i = 0; i < chest.size() && add > 0; i++) {
			ItemStack stack = chest.getStack(i);
			if (stack.isOf(item) && stack.getCount() < stack.getMaxCount()) {
				int amount = Math.min(add, stack.getMaxCount() - stack.getCount());
				stack.increment(amount); add -= amount;
			} else if (stack.isEmpty()) { chest.setStack(i, new ItemStack(item, add)); add = 0; }
		}
	}

	private static void buildOutpost(ServerWorld world, GulagCampState camp) {
		int z = camp.railFront;
		BlockPos corner = camp.campCenter.add(12, 0, z - 4);
		for (int x = 0; x <= 6; x++) for (int dz = 0; dz <= 6; dz++) grade(world, corner.add(x, 0, dz));
		BlockPos depot = camp.campCenter.add(14, -2, z - 2);
		BlockState depotGround = world.getBlockState(depot);
		if (!(depotGround.isAir() || depotGround.isOf(Blocks.DIRT) || depotGround.isOf(Blocks.STONE)
				|| depotGround.isOf(Blocks.SNOW_BLOCK) || depotGround.isOf(Blocks.GRAVEL))) return;
		// Only build on clear, solid terrain. The player can clear obstructions.
		for (int x = 0; x <= 6; x++) for (int dz = 0; dz <= 6; dz++) {
			BlockPos p = corner.add(x, 0, dz);
			if (!loaded(world, p) || !canSupport(world, p.down())) return;
			for (int y = 0; y <= 4; y++) {
				BlockPos q = p.up(y);
				if (!world.getBlockState(q).isAir() && !world.getBlockState(q).isOf(Blocks.SNOW) && !(y == 0 && world.getBlockState(q).isOf(Blocks.SNOW_BLOCK))) return;
				if (!world.getOtherEntities(null, new Box(q), e -> e.isAlive()).isEmpty()) return;
			}
		}
		for (int x = 0; x <= 6; x++) for (int dz = 0; dz <= 6; dz++) {
			BlockPos floor = corner.add(x, 0, dz);
			if (world.getBlockState(floor).isOf(Blocks.SNOW_BLOCK)) world.setBlockState(floor, Blocks.AIR.getDefaultState(), 3);
			if (!world.getBlockState(floor.down()).isSolidBlock(world, floor.down())) world.setBlockState(floor.down(), Blocks.GRAVEL.getDefaultState(), 3);
			world.setBlockState(corner.add(x, 4, dz), Blocks.SPRUCE_SLAB.getDefaultState(), 3);
			if (dz == 0) for (int y = 0; y < 4; y++) world.setBlockState(corner.add(x, y, dz), Blocks.SPRUCE_PLANKS.getDefaultState(), 3);
		}
		for (int x : new int[]{0, 6}) for (int dz : new int[]{0, 6}) for (int y = 0; y < 4; y++)
			world.setBlockState(corner.add(x, y, dz), Blocks.SPRUCE_LOG.getDefaultState(), 3);
		world.setBlockState(camp.campCenter.add(14, -2, z - 2), Blocks.CHEST.getDefaultState(), 3);
		if (world.getBlockEntity(camp.campCenter.add(14, -2, z - 2)) instanceof ChestBlockEntity chest) {
			chest.setStack(0, new ItemStack(Items.SPRUCE_PLANKS, 24));
			chest.setStack(1, new ItemStack(Items.RAIL, 24));
			chest.setStack(2, new ItemStack(ModItems.TRACK_HAMMER));
			chest.setStack(3, new ItemStack(ModItems.TRACK_WRENCH));
			chest.setStack(4, new ItemStack(ModItems.BALANDA, 3));
			chest.setStack(5, new ItemStack(Items.IRON_NUGGET, 24));
			chest.markDirty();
		}
		world.setBlockState(corner.add(4, 0, 2), Blocks.CAMPFIRE.getDefaultState(), 3);
		world.setBlockState(corner.add(3, 3, 3), Blocks.LANTERN.getDefaultState(), 3);
		for (int x : new int[]{1, 3}) {
			BlockPos foot = corner.add(x, 0, 4);
			BlockState bed = Blocks.GRAY_BED.getDefaultState().with(BedBlock.FACING, Direction.SOUTH);
			world.setBlockState(foot, bed.with(BedBlock.PART, BedPart.FOOT), 3);
			world.setBlockState(foot.south(), bed.with(BedBlock.PART, BedPart.HEAD), 3);
		}
		for (int x : new int[]{0, 1, 2, 3, 4, 5, 6}) {
			MobEntity worker = ModEntities.PRISONER.create(world);
			if (worker != null) { worker.refreshPositionAndAngles(corner.getX() + x + 0.5, corner.getY() + 1, corner.getZ() + 5.5, 0, 0); world.spawnEntity(worker); }
		}
		camp.outpostZ = z;
		camp.markDirty();
		for (var player : world.getPlayers()) if (player.getBlockPos().isWithinDistance(corner, 80))
			player.sendMessage(Text.literal("§e[БРИГАДА] §fВпереди построена рабочая база: припасы и укрытие от холода."), false);
	}
}
