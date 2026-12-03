package com.gulagcraft.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.UUID;

public class GulagCampState extends PersistentState {
	public boolean campBuilt = false;
	public boolean railUpgraded = false;
	public boolean constructionReady = false;
	public int approachBuilt = 0;
	public boolean mineOpened = false;
	public int railFront = 18;
	public int outpostZ = 0;
	public int guardedOutpostZ = 0;
	public long lastSupplyDay = -1;
	public long choreDay = -1;
	public int choreFlags;
	public final Set<UUID> issuedStarterKits = new HashSet<>();
	public final Set<UUID> mealClaims = new HashSet<>();
	public int coalDelivered = 0;
	public transient long lastRailNpcTick = -100;
	public transient long lastCoalNpcTick = -100;
	public boolean crewExpanded = false;
	public int crewPopulationVersion = 0;
	public int railSchema = 0;
	public boolean nailSuppliesSeeded = false;
	public int mineStrain = 0;
	public int storyStage = 0;
	public int storyRailWork = 0;
	public int storyLastRailZ = -1;
	public BlockPos campCenter = BlockPos.ORIGIN;
	public final Map<UUID, Integer> questStages = new HashMap<>();
	public final Map<BlockPos, Long> coalRegrowth = new HashMap<>();

	public static GulagCampState createFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		GulagCampState state = new GulagCampState();
		state.campBuilt = nbt.getBoolean("CampBuilt");
		state.railUpgraded = nbt.getBoolean("RailUpgraded");
		state.constructionReady = nbt.getBoolean("ConstructionReady");
		state.approachBuilt = nbt.getInt("ApproachBuilt");
		state.mineOpened = nbt.getBoolean("MineOpened");
		state.railFront = nbt.contains("RailFront") ? nbt.getInt("RailFront") : 18;
		state.outpostZ = nbt.getInt("OutpostZ");
		state.guardedOutpostZ = nbt.getInt("GuardedOutpostZ");
		state.lastSupplyDay = nbt.contains("LastSupplyDay") ? nbt.getLong("LastSupplyDay") : -1;
		for (String id : nbt.getCompound("IssuedStarterKits").getKeys()) {
			try { state.issuedStarterKits.add(UUID.fromString(id)); }
			catch (IllegalArgumentException ignored) { }
		}
		state.choreDay = nbt.contains("ChoreDay") ? nbt.getLong("ChoreDay") : -1;
		state.choreFlags = nbt.getInt("ChoreFlags");
		for (String id : nbt.getCompound("MealClaims").getKeys()) {
			try { state.mealClaims.add(UUID.fromString(id)); }
			catch (IllegalArgumentException ignored) { }
		}
		state.coalDelivered = nbt.getInt("CoalDelivered");
		state.crewExpanded = nbt.getBoolean("CrewExpanded");
		state.crewPopulationVersion = nbt.getInt("CrewPopulationVersion");
		state.railSchema = nbt.getInt("RailSchema");
		state.nailSuppliesSeeded = nbt.getBoolean("NailSuppliesSeeded");
		state.mineStrain = nbt.getInt("MineStrain");
		state.storyStage = nbt.getInt("StoryStage");
		state.storyRailWork = nbt.getInt("StoryRailWork");
		state.storyLastRailZ = nbt.contains("StoryLastRailZ") ? nbt.getInt("StoryLastRailZ") : -1;
		state.campCenter = new BlockPos(nbt.getInt("CampX"), nbt.getInt("CampY"), nbt.getInt("CampZ"));
		NbtCompound q = nbt.getCompound("Quests");
		for (String key : q.getKeys()) {
			try {
				state.questStages.put(UUID.fromString(key), q.getInt(key));
			} catch (IllegalArgumentException ignored) {}
		}
		NbtCompound coal = nbt.getCompound("CoalRegrowth");
		for (String key : coal.getKeys()) {
			try { state.coalRegrowth.put(BlockPos.fromLong(Long.parseLong(key)), coal.getLong(key)); }
			catch (NumberFormatException ignored) { }
		}
		return state;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		nbt.putBoolean("CampBuilt", campBuilt);
		nbt.putBoolean("RailUpgraded", railUpgraded);
		nbt.putBoolean("ConstructionReady", constructionReady);
		nbt.putInt("ApproachBuilt", approachBuilt);
		nbt.putBoolean("MineOpened", mineOpened);
		nbt.putInt("RailFront", railFront);
		nbt.putInt("OutpostZ", outpostZ);
		nbt.putInt("GuardedOutpostZ", guardedOutpostZ);
		nbt.putLong("LastSupplyDay", lastSupplyDay);
		NbtCompound kits = new NbtCompound();
		for (UUID id : issuedStarterKits) kits.putBoolean(id.toString(), true);
		nbt.put("IssuedStarterKits", kits);
		nbt.putLong("ChoreDay", choreDay);
		nbt.putInt("ChoreFlags", choreFlags);
		NbtCompound meals = new NbtCompound();
		for (UUID id : mealClaims) meals.putBoolean(id.toString(), true);
		nbt.put("MealClaims", meals);
		nbt.putInt("CoalDelivered", coalDelivered);
		nbt.putBoolean("CrewExpanded", crewExpanded);
		nbt.putInt("CrewPopulationVersion", crewPopulationVersion);
		nbt.putInt("RailSchema", railSchema);
		nbt.putBoolean("NailSuppliesSeeded", nailSuppliesSeeded);
		nbt.putInt("MineStrain", mineStrain);
		nbt.putInt("StoryStage", storyStage);
		nbt.putInt("StoryRailWork", storyRailWork);
		nbt.putInt("StoryLastRailZ", storyLastRailZ);
		nbt.putInt("CampX", campCenter.getX());
		nbt.putInt("CampY", campCenter.getY());
		nbt.putInt("CampZ", campCenter.getZ());
		NbtCompound q = new NbtCompound();
		for (Map.Entry<UUID, Integer> e : questStages.entrySet()) {
			q.putInt(e.getKey().toString(), e.getValue());
		}
		nbt.put("Quests", q);
		NbtCompound coal = new NbtCompound();
		for (Map.Entry<BlockPos, Long> e : coalRegrowth.entrySet()) coal.putLong(Long.toString(e.getKey().asLong()), e.getValue());
		nbt.put("CoalRegrowth", coal);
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
