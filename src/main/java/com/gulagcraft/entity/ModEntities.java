package com.gulagcraft.entity;

import com.gulagcraft.GulagCraftMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
	public static final EntityType<ShtefanovEntity> SHTEFANOV = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "shtefanov"),
			EntityType.Builder.create(ShtefanovEntity::new, SpawnGroup.CREATURE)
					.dimensions(0.6f, 1.95f)
					.build()
	);

	public static final EntityType<PrisonerEntity> PRISONER = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "prisoner"),
			EntityType.Builder.create(PrisonerEntity::new, SpawnGroup.CREATURE)
					.dimensions(0.6f, 1.95f)
					.build()
	);

	public static final EntityType<CampVendorEntity> CAMP_VENDOR = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "camp_vendor"),
			EntityType.Builder.create(CampVendorEntity::new, SpawnGroup.CREATURE)
					.dimensions(0.6f, 1.95f)
					.build()
	);

	public static final EntityType<WardenGuardEntity> WARDEN_GUARD = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "warden_guard"),
			EntityType.Builder.create(WardenGuardEntity::new, SpawnGroup.MONSTER)
					.dimensions(1.6f, 5.0f)
					.build()
	);

	public static final EntityType<CosmicHandEntity> COSMIC_HAND = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "cosmic_hand"),
			EntityType.Builder.create(CosmicHandEntity::new, SpawnGroup.MISC)
					.dimensions(4.0f, 1.5f)
					.build()
	);

	public static final EntityType<BomberEntity> BOMBER = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "bomber"),
			EntityType.Builder.create(BomberEntity::new, SpawnGroup.MISC)
					.dimensions(6.0f, 3.0f)
					.build()
	);

	public static final EntityType<MilitaryVehicleEntity> MILITARY_VEHICLE = Registry.register(
			Registries.ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "military_vehicle"),
			EntityType.Builder.create(MilitaryVehicleEntity::new, SpawnGroup.MISC)
					.dimensions(4.0f, 3.0f)
					.build()
	);

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(SHTEFANOV, ShtefanovEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PRISONER, PrisonerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CAMP_VENDOR, CampVendorEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(WARDEN_GUARD, WardenGuardEntity.createAttributes());
	}
}
