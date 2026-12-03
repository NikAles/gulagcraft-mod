package com.gulagcraft.entity;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.util.GulagSchedule;
import com.gulagcraft.world.GulagCampState;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Gives camp residents destinations without controlling unrelated spawned NPCs. */
final class CampWorkerRoutine {
	static void tick(PathAwareEntity worker) {
		if (!(worker.getWorld() instanceof ServerWorld world) || world.getRegistryKey() != World.OVERWORLD) return;
		if (GulagCraftMod.isRollCall(world)) { worker.getNavigation().stop(); return; }
		GulagCampState camp = GulagCampState.getServerState(world);
		BlockPos activeBase = camp.outpostZ == 0 ? camp.campCenter : camp.campCenter.add(15, 0, camp.outpostZ);
		if (!camp.campBuilt || (!worker.getBlockPos().isWithinDistance(camp.campCenter, 45) && !worker.getBlockPos().isWithinDistance(activeBase, 45))) return;
		GulagSchedule.Phase phase = GulagSchedule.getPhase(world.getTimeOfDay());
		boolean mine = (worker.getUuid().hashCode() & 1) == 0
				&& (camp.outpostZ == 0 || worker.getBlockPos().isWithinDistance(camp.campCenter, 35));
		boolean forward = !mine && camp.outpostZ > 0 && worker.getBlockPos().isWithinDistance(activeBase, 45);
		BlockPos destination = forward ? switch (phase) {
			case MORNING_WORK, EVENING_WORK -> camp.campCenter.add(10, 0, camp.railFront);
			default -> activeBase;
		} : switch (phase) {
			case MORNING_WORK, EVENING_WORK -> mine ? camp.campCenter.add(-14, 0, 6) : camp.campCenter.add(10, 0, camp.railFront);
			case LUNCH, DINNER -> camp.campCenter.add(14, 0, -10);
			case SLEEP -> camp.campCenter.add(-15, 0, -16);
			default -> camp.campCenter.add(-6, 0, -7);
		};
		if (worker.age % 100 == 0 && !worker.getBlockPos().isWithinDistance(destination, 3)) {
			worker.getNavigation().startMovingTo(destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5, 0.8);
		}
		if (phase.workShift && worker.age % 40 == 0 && worker.getBlockPos().isWithinDistance(destination, 5)) {
			if (worker instanceof PrisonerEntity) {
				if (mine) CampWorkActions.mine(world, camp, worker);
				else CampWorkActions.buildRail(world, camp, worker);
			} else worker.swingHand(Hand.MAIN_HAND);
		}
	}
}
