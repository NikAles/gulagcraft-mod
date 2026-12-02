package com.gulagcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BarbedWireBlock extends Block {
	public BarbedWireBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
		entity.slowMovement(state, new Vec3d(0.25, 0.1, 0.25));
		if (!world.isClient) {
			entity.damage(world.getDamageSources().cactus(), 1.5f);
		}
	}
}
