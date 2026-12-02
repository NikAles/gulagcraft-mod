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
import net.minecraft.world.World;

public class SovietIceCreamItem extends Item {
	public SovietIceCreamItem(Settings settings) {
		super(settings);
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		if (!world.isClient && user instanceof PlayerEntity player) {
			player.sendMessage(Text.literal("§7§oНостальгия..."), true);
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 240, 0));
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 240, 0));

			// Громкие страшные крики прямо в голову и вдали
			world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GHAST_SCREAM, SoundCategory.MASTER, 3.0f, 0.40f);
			world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_SCREAM, SoundCategory.MASTER, 2.5f, 0.35f);
			world.playSound(null, player.getBlockPos(), SoundEvents.AMBIENT_CAVE.value(), SoundCategory.MASTER, 3.0f, 0.50f);
		}
		return super.finishUsing(stack, world, user);
	}
}
