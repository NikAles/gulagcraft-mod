package com.gulagcraft.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class HandcuffsItem extends Item {
	public HandcuffsItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
		if (!user.getWorld().isClient) {
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4));
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1));
			user.getWorld().playSound(null, entity.getBlockPos(), SoundEvents.BLOCK_ANVIL_PLACE, SoundCategory.PLAYERS, 0.6f, 1.5f);
			user.sendMessage(Text.literal("§c[Конвой] §fГражданин задержан до выяснения!"), true);
			if (!user.getAbilities().creativeMode) {
				stack.decrement(1);
			}
		}
		return ActionResult.SUCCESS;
	}
}
