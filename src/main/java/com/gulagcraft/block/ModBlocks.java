package com.gulagcraft.block;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
	public static final Block SUPPLY_CRATE = Registry.register(Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "supply_crate"),
			new Block(AbstractBlock.Settings.copy(Blocks.BARREL).strength(3.0f).nonOpaque()));
	public static final Block SLEEPER_CRATE = registerCrate("sleeper_crate");
	public static final Block RAIL_CRATE = registerCrate("rail_crate");
	public static final Block FASTENER_CRATE = registerCrate("fastener_crate");
	private static Block registerCrate(String name) {
		return Registry.register(Registries.BLOCK, Identifier.of(GulagCraftMod.MOD_ID, name),
				new Block(AbstractBlock.Settings.copy(Blocks.BARREL).strength(3.0f).nonOpaque()));
	}
	public static final Block MINE_SUPPORT = Registry.register(Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "mine_support"),
			new Block(AbstractBlock.Settings.copy(Blocks.SPRUCE_PLANKS).strength(3.0f).nonOpaque()));
	public static final Block RAIL_WORK = Registry.register(Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "rail_work"),
			new RailWorkBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(4.0f).nonOpaque()));
	public static final Block PROPAGANDA_SPEAKER = Registry.register(
			Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "propaganda_speaker"),
			new PropagandaSpeakerBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(2.0f))
	);

	public static final Block MONUMENT_BLOCK = Registry.register(
			Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "monument_block"),
			new MonumentBlock(AbstractBlock.Settings.copy(Blocks.STONE).strength(2.5f))
	);

	public static final Block BARBED_WIRE = Registry.register(
			Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "barbed_wire"),
			new BarbedWireBlock(AbstractBlock.Settings.copy(Blocks.COBWEB).noCollision().nonOpaque().strength(3.0f))
	);

	public static final Block BILLBOARD_CORE = Registry.register(
			Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "billboard_core"),
			new BillboardBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(3.0f).luminance(state -> 12))
	);

	public static final Block GULAG_CASINO = Registry.register(
			Registries.BLOCK,
			Identifier.of(GulagCraftMod.MOD_ID, "gulag_casino"),
			new GulagCasinoBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(3.0f).luminance(state -> 8))
	);

	public static void initialize() {
	}
}
