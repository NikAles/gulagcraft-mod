package com.gulagcraft.entity;

import com.gulagcraft.item.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;

public class WardenGuardEntity extends PathAwareEntity {
	private static final List<String> INSULTS = List.of(
			"§4[Надзиратель] §fЧё вылупился, доходяга?! Пшёл работать, падаль!",
			"§4[Надзиратель] §fЕщё слово вякнешь — дубиной по хребту перетяну! Марш в забой!",
			"§4[Надзиратель] §fУ нас тут не курорт, гнида ленивая! Не отлынивай, копай уголь!",
			"§4[Надзиратель] §fРазговорчики в строю?! Вали рельсы класть, дармоед!"
	);

	public WardenGuardEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setCustomName(Text.literal("§cНадзиратель"));
		this.setCustomNameVisible(true);
		if (!world.isClient && this.getMainHandStack().isEmpty()) {
			this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GUARD_BATON));
		}
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new MeleeAttackGoal(this, 1.2D, false));
		this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.7D));
		this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
		this.targetSelector.add(1, new RevengeGoal(this));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 36.0);
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND) {
			String msg = INSULTS.get(this.getRandom().nextInt(INSULTS.size()));
			player.sendMessage(Text.literal(msg), false);
			player.damage(this.getWorld().getDamageSources().mobAttack(this), 1.5f);
			player.takeKnockback(1.2, this.getX() - player.getX(), this.getZ() - player.getZ());
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
			this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.ENTITY_PILLAGER_HURT, SoundCategory.HOSTILE, 1.4f, 0.5f);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
