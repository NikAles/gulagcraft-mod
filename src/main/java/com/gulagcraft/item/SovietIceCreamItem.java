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
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200, 0));
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 0));

			// Страшные крики где-то вдалеке
			double offsetX = (world.random.nextBoolean() ? 1 : -1) * 18.0;
			double offsetZ = (world.random.nextBoolean() ? 1 : -1) * 18.0;
			world.playSound(
					null,
					player.getX() + offsetX,
					player.getY(),
					player.getZ() + offsetZ,
					SoundEvents.ENTITY_GHAST_SCREAM,
					SoundCategory.AMBIENT,
					0.55f,
					0.45f
			);
		}
		return super.finishUsing(stack, world, user);
	}
}
