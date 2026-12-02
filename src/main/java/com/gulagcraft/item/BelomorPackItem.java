package com.gulagcraft.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BelomorPackItem extends Item {
	public BelomorPackItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && world instanceof ServerWorld serverWorld) {
			Vec3d look = user.getRotationVec(1.0F);
			serverWorld.spawnParticles(
					ParticleTypes.CAMPFIRE_COSY_SMOKE,
					user.getX() + look.x * 0.8,
					user.getEyeY() - 0.1,
					user.getZ() + look.z * 0.8,
					12, 0.2, 0.2, 0.2, 0.02
			);
			user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 300, 0));
			user.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 60, 0));
			user.sendMessage(Text.literal("§7[Беломорканал] §fПерекур окончен — возвращайтесь к работе!"), true);
			world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.PLAYERS, 0.9f, 1.2f);
			user.getItemCooldownManager().set(this, 40);
			if (!user.getAbilities().creativeMode) {
				stack.decrement(1);
			}
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
