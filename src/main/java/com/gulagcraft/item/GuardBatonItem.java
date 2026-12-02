package com.gulagcraft.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public class GuardBatonItem extends SwordItem {
	public GuardBatonItem(Settings settings) {
		super(ToolMaterials.IRON, settings);
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!attacker.getWorld().isClient) {
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1));
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0));
			target.takeKnockback(1.5, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
			attacker.getWorld().playSound(null, target.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.PLAYERS, 1.0f, 0.8f);
			if (attacker instanceof PlayerEntity player) {
				player.sendMessage(Text.literal("§c[Надзиратель] §fПройдёмте в изолятор!"), true);
			}
		}
		return super.postHit(stack, target, attacker);
	}
}
