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

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(SHTEFANOV, ShtefanovEntity.createAttributes());
	}
}
