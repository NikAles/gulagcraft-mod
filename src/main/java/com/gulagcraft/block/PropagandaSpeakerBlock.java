package com.gulagcraft.block;

import com.gulagcraft.item.ModItems;
import com.gulagcraft.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PropagandaSpeakerBlock extends Block {
	public PropagandaSpeakerBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient) {
			if (player.getItemCooldownManager().isCoolingDown(ModItems.PROPAGANDA_SPEAKER)) {
				return ActionResult.PASS;
			}
			player.getItemCooldownManager().set(ModItems.PROPAGANDA_SPEAKER, 600);
			world.playSound(null, pos, ModSounds.STALIN_SPEECH, SoundCategory.BLOCKS, 2.5f, 1.0f);
		}
		return ActionResult.SUCCESS;
	}
}
