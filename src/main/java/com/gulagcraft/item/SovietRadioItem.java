package com.gulagcraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class SovietRadioItem extends Item {
	private static final List<String> BROADCASTS = List.of(
			"§e[Радио «Маяк»] §fВнимание! В стране наступил небывалый подъём добычи булыжника!",
			"§e[Радио «Маяк»] §fПогода в Воркуте: снег, метель и уверенность в завтрашнем дне.",
			"§e[Радио «Маяк»] §fТоварищи! Передаём утреннюю производственную гимнастику с киркой.",
			"§e[Радио «Маяк»] §fСводка с полей: урожай свёклы превзошёл все ожидания Госплана!"
	);

	public SovietRadioItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			String msg = BROADCASTS.get(world.random.nextInt(BROADCASTS.size()));
			user.sendMessage(Text.literal(msg), false);
			world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 1.0f, 0.8f);
			user.getItemCooldownManager().set(this, 30);
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
