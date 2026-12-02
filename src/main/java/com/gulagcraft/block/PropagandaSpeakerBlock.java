package com.gulagcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class PropagandaSpeakerBlock extends Block {
	private static final List<String> SLOGANS = List.of(
			"§c[Громкоговоритель] §fВнимание! Пятилетку — в три дня! Копать не прекращать!",
			"§c[Громкоговоритель] §fГраждане! Кто не работает, тот получает баланду без хлеба!",
			"§c[Громкоговоритель] §fНапоминаем: уныние — проявление неблагонадёжности. Улыбайтесь!",
			"§c[Громкоговоритель] §fТоварищи! Все излишки алмазов сдать в фонд Госплана!"
	);

	public PropagandaSpeakerBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient && world.getServer() != null) {
			String msg = SLOGANS.get(world.random.nextInt(SLOGANS.size()));
			world.getServer().getPlayerManager().broadcast(Text.literal(msg), false);
			world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.BLOCKS, 1.0f, 0.7f);
		}
		return ActionResult.SUCCESS;
	}
}
