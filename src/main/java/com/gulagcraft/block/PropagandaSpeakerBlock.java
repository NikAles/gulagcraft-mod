package com.gulagcraft.block;

import com.gulagcraft.item.ModItems;
import com.gulagcraft.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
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
			player.getItemCooldownManager().set(ModItems.PROPAGANDA_SPEAKER, 80);
			// The existing speech recordings are identified as synthetic in the project history.
			world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.BLOCKS, 1.0f, 0.7f);
		}
		return ActionResult.SUCCESS;
	}
}
