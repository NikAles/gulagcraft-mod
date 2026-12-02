package com.gulagcraft.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GulagCampState extends PersistentState {
	public boolean campBuilt = false;
	public BlockPos campCenter = BlockPos.ORIGIN;
	public final Map<UUID, Integer> questStages = new HashMap<>();

	public static GulagCampState createFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		GulagCampState state = new GulagCampState();
		state.campBuilt = nbt.getBoolean("CampBuilt");
		state.campCenter = new BlockPos(nbt.getInt("CampX"), nbt.getInt("CampY"), nbt.getInt("CampZ"));
		NbtCompound q = nbt.getCompound("Quests");
		for (String key : q.getKeys()) {
			try {
				state.questStages.put(UUID.fromString(key), q.getInt(key));
			} catch (IllegalArgumentException ignored) {}
		}
		return state;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		nbt.putBoolean("CampBuilt", campBuilt);
		nbt.putInt("CampX", campCenter.getX());
		nbt.putInt("CampY", campCenter.getY());
		nbt.putInt("CampZ", campCenter.getZ());
		NbtCompound q = new NbtCompound();
		for (Map.Entry<UUID, Integer> e : questStages.entrySet()) {
			q.putInt(e.getKey().toString(), e.getValue());
		}
		nbt.put("Quests", q);
		return nbt;
	}

	public int getQuestStage(UUID uuid) {
		return questStages.getOrDefault(uuid, 0);
	}

	public void setQuestStage(UUID uuid, int stage) {
		questStages.put(uuid, stage);
		markDirty();
	}

	public static GulagCampState getServerState(ServerWorld overworld) {
		PersistentStateManager manager = overworld.getPersistentStateManager();
		Type<GulagCampState> type = new Type<>(
				GulagCampState::new,
				GulagCampState::createFromNbt,
				null
		);
		return manager.getOrCreate(type, "gulagcraft_camp_state");
	}
}
