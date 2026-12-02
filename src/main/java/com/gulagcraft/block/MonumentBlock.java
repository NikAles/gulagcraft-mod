package com.gulagcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class MonumentBlock extends Block {
	private static final List<String> QUOTES = List.of(
			"§4[Бюст Вождя] §fЖить стало лучше, товарищи. Жить стало веселее!",
			"§4[Бюст Вождя] §fКадры решают всё! Вот тебе уголёк за верный труд.",
			"§4[Бюст Вождя] §fНеважно, кто как копает — важно, кто как сдаёт норму!",
			"§4[Бюст Вождя] §fТрудись на совесть, и Родина тебя не забудет!"
	);

	public MonumentBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient) {
			String q = QUOTES.get(world.random.nextInt(QUOTES.size()));
			player.sendMessage(Text.literal(q), false);
			if (!player.getItemCooldownManager().isCoolingDown(Items.COAL)) {
				ItemStack coal = new ItemStack(Items.COAL, 1);
				if (!player.getInventory().insertStack(coal)) {
					player.dropItem(coal, false);
				}
				player.getItemCooldownManager().set(Items.COAL, 100);
			}
			world.playSound(null, pos, SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, SoundCategory.BLOCKS, 1.0f, 0.5f);
		}
		return ActionResult.SUCCESS;
	}
}
