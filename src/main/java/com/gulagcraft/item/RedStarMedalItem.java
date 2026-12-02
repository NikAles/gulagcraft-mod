package com.gulagcraft.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class RedStarMedalItem extends Item {
	public RedStarMedalItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 600, 2));
			user.sendMessage(Text.literal("§c★ [Ударник пятилетки] §fПлан перевыполнен на 300%!"), false);
			world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
			user.getItemCooldownManager().set(this, 600);
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
