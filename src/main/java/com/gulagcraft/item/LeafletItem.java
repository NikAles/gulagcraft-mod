package com.gulagcraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class LeafletItem extends Item {
	private static final List<String> TEXTS = List.of(
			"§6[ЛИСТОВКА] §fВсё идёт строго по плану! Замедление интернета — для вашей же безопасности.",
			"§6[ЛИСТОВКА] §fИмпортозамещение алмазов булыжником выполнено на 146%!",
			"§6[ЛИСТОВКА] §fКурс изумруда стабилен: один изумруд равен одному изумруду.",
			"§6[ЛИСТОВКА] §fБлокировки редстоуна временные, просто подождите до следующего вайпа."
	);

	public LeafletItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			String msg = TEXTS.get(world.random.nextInt(TEXTS.size()));
			user.sendMessage(Text.literal(msg), false);
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
