package com.gulagcraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FoodCouponItem extends Item {
	public FoodCouponItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			int roll = world.random.nextInt(10);
			ItemStack reward;
			if (roll < 5) {
				reward = new ItemStack(ModItems.BALANDA);
				user.sendMessage(Text.literal("§e[Столовая] §fПолучите баланду по талону!"), false);
			} else if (roll < 8) {
				reward = new ItemStack(ModItems.CHIFIR);
				user.sendMessage(Text.literal("§e[Столовая] §fВам выдан горячий чифир!"), false);
			} else {
				reward = new ItemStack(ModItems.SOVIET_ICE_CREAM);
				user.sendMessage(Text.literal("§b[Столовая] §fПовезло! Выдали пломбир по ГОСТу!"), false);
			}
			if (!user.getInventory().insertStack(reward)) {
				user.dropItem(reward, false);
			}
			if (!user.getAbilities().creativeMode) {
				stack.decrement(1);
			}
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
