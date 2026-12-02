package com.gulagcraft.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class BillboardBlockEntity extends BlockEntity {
	public BillboardBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.BILLBOARD, pos, state);
	}
}
