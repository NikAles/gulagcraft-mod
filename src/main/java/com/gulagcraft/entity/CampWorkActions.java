package com.gulagcraft.entity;

import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.block.RailWorkBlock;
import com.gulagcraft.item.ModItems;
import com.gulagcraft.world.GulagCampState;
import com.gulagcraft.world.RailConstruction;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** The crew changes real world state, but never takes anything from players. */
final class CampWorkActions {
	private CampWorkActions() { }

	static boolean mine(ServerWorld world, GulagCampState camp, PathAwareEntity worker) {
		if (world.getTime() - camp.lastCoalNpcTick < 80) return false;
		BlockPos barrelPos = camp.campCenter.add(-11, 0, 6);
		if (!(world.getBlockEntity(barrelPos) instanceof Inventory barrel) || !hasRoom(barrel, Items.COAL)) return false;
		BlockPos target = null;
		for (int x = -21; x <= -13 && target == null; x++) for (int z = -3; z <= 5 && target == null; z++) for (int y = 0; y <= 4; y++) {
			BlockPos p = camp.campCenter.add(x, y, z);
			if (!p.isWithinDistance(worker.getBlockPos(), 4.5) || !world.getBlockState(p).isOf(Blocks.COAL_ORE)) continue;
			for (Direction direction : Direction.values()) if (world.getBlockState(p.offset(direction)).isAir()) { target = p; break; }
			if (target != null) break;
		}
		if (target == null) return false;
		worker.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GULAG_PICKAXE));
		worker.getLookControl().lookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
		worker.swingHand(Hand.MAIN_HAND);
		world.setBlockState(target, Blocks.AIR.getDefaultState(), 3);
		camp.coalRegrowth.put(target.toImmutable(), world.getTime() + 300);
		camp.lastCoalNpcTick = world.getTime();
		camp.markDirty();
		addOne(barrel, Items.COAL);
		world.playSound(null, target, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 0.6f, 0.8f);
		world.spawnParticles(ParticleTypes.SMOKE, target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5, 5, 0.2, 0.2, 0.2, 0.01);
		return true;
	}

	static boolean buildRail(ServerWorld world, GulagCampState camp, PathAwareEntity worker) {
		if (!camp.constructionReady || world.getTime() - camp.lastRailNpcTick < 80) return false;
		BlockPos start = camp.campCenter.add(7, 0, camp.railFront);
		if (!start.add(1, 0, 0).isWithinDistance(worker.getBlockPos(), 5)) return false;
		BlockState middle = world.getBlockState(start.add(1, 0, 0));
		if (!middle.isOf(ModBlocks.RAIL_WORK)) return false;
		int step = middle.get(RailWorkBlock.STEP);
		if (step >= 5) return false;
		for (int part = 0; part < 3; part++) {
			BlockState state = world.getBlockState(start.add(part, 0, 0));
			if (!state.isOf(ModBlocks.RAIL_WORK) || state.get(RailWorkBlock.STEP) != step) return false;
		}
		BlockPos store = RailConstruction.supplyStore(world, camp.outpostZ == 0 ? camp.campCenter.add(6, 0, 2) : camp.campCenter.add(14, 0, camp.outpostZ - 2));
		if (!(world.getBlockEntity(store) instanceof Inventory supplies)) return false;
		Item material = step == 0 ? Items.SPRUCE_PLANKS : step == 1 ? Items.RAIL : step == 2 ? Items.IRON_NUGGET : null;
		if (material != null && !takeOne(supplies, material)) return false;
		Item shown = step == 0 ? ModItems.CARRY_SLEEPER : step == 1 ? ModItems.CARRY_RAIL : step == 2 ? ModItems.CARRY_NAILS : step == 3 ? ModItems.TRACK_HAMMER : ModItems.TRACK_WRENCH;
		worker.equipStack(EquipmentSlot.MAINHAND, new ItemStack(shown));
		worker.getLookControl().lookAt(start.getX() + 1.5, start.getY() + 0.3, start.getZ() + 0.5);
		worker.swingHand(Hand.MAIN_HAND);
		for (int part = 0; part < 3; part++) {
			BlockPos p = start.add(part, 0, 0);
			world.setBlockState(p, world.getBlockState(p).with(RailWorkBlock.STEP, step + 1), 3);
		}
		if (step == 4) camp.railFront++;
		camp.lastRailNpcTick = world.getTime();
		camp.markDirty();
		world.playSound(null, start, step == 0 ? SoundEvents.BLOCK_WOOD_PLACE : SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.45f, 1.0f);
		world.spawnParticles(ParticleTypes.CRIT, start.getX()+1.5, start.getY()+0.4, start.getZ()+0.5, 5, 0.4, 0.1, 0.3, 0.03);
		return true;
	}

	private static boolean hasRoom(Inventory inv, Item item) {
		for (int i = 0; i < inv.size(); i++) {
			ItemStack stack = inv.getStack(i);
			if (stack.isEmpty() || (stack.isOf(item) && stack.getCount() < stack.getMaxCount())) return true;
		}
		return false;
	}
	private static void addOne(Inventory inv, Item item) {
		for (int i = 0; i < inv.size(); i++) {
			ItemStack stack = inv.getStack(i);
			if (stack.isOf(item) && stack.getCount() < stack.getMaxCount()) { stack.increment(1); inv.markDirty(); return; }
			if (stack.isEmpty()) { inv.setStack(i, new ItemStack(item)); inv.markDirty(); return; }
		}
	}
	private static boolean takeOne(Inventory inv, Item item) {
		for (int i = 0; i < inv.size(); i++) if (inv.getStack(i).isOf(item)) { inv.getStack(i).decrement(1); inv.markDirty(); return true; }
		return false;
	}
}
