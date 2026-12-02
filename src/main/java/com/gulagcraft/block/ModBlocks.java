package com.gulagcraft.block;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
	public static final Block PROPAGANDA_SPEAKER = Registry.register(
			Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "propaganda_speaker"),
			new PropagandaSpeakerBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(2.0f))
	);

	public static void initialize() {
	}
}
