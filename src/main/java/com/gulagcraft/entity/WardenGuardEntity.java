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
	private static final List<String> LINES = List.of(
			"§c[Надзиратель] §fНорма не выполнена! Марш в забой!",
			"§c[Надзиратель] §fСтоять! Предъявить талон на воздух!",
			"§c[Надзиратель] §fКто не копает — тот пробует мою дубинку!"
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
		this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15D, false));
		this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.7D));
		this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
		this.targetSelector.add(1, new RevengeGoal(this));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 80.0)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND) {
			String msg = LINES.get(this.getRandom().nextInt(LINES.size()));
			player.sendMessage(Text.literal(msg), false);
			this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.ENTITY_PILLAGER_AMBIENT, SoundCategory.HOSTILE, 1.2f, 0.55f);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
