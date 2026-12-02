package com.gulagcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;

public class RailWorkBlock extends Block {
	public static final IntProperty PART = IntProperty.of("part", 0, 2);
	// Empty bed, sleeper, rail, fasteners, hammer, tightened and complete.
	public static final IntProperty STEP = IntProperty.of("step", 0, 5);
	private static final VoxelShape SHAPE = Block.createCuboidShape(0, 0, 0, 16, 5, 16);
	public RailWorkBlock(Settings settings) { super(settings); setDefaultState(getStateManager().getDefaultState().with(PART, 1).with(STEP, 0)); }
	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(PART, STEP); }
	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }
	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }
}
