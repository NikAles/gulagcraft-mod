package com.gulagcraft.block;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlockEntities {
	public static final BlockEntityType<BillboardBlockEntity> BILLBOARD = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			Identifier.of(GulagCraftMod.MOD_ID, "billboard"),
			BlockEntityType.Builder.create(BillboardBlockEntity::new, ModBlocks.BILLBOARD_CORE).build(null)
	);

	public static void initialize() {
	}
}
