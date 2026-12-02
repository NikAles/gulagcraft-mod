package com.gulagcraft.block;

import com.gulagcraft.item.LeafletItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BillboardBlock extends BlockWithEntity {
	public static final MapCodec<BillboardBlock> CODEC = createCodec(BillboardBlock::new);

	public BillboardBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new BillboardBlockEntity(pos, state);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient) {
			ItemStack leaflet = LeafletItem.createWithRandomText(world.random);
			if (!player.getInventory().insertStack(leaflet)) {
				player.dropItem(leaflet, false);
			}
			player.sendMessage(Text.literal("§c[Агит-щит] §fВозьмите листовку с подробностями контракта!"), true);
		}
		return ActionResult.SUCCESS;
	}
}
