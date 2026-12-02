package com.gulagcraft.entity;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.network.OpenShopPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class CampVendorEntity extends PathAwareEntity {
	public CampVendorEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setCustomName(Text.literal("§6Завхоз (Магазин)"));
		this.setCustomNameVisible(true);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
			int labor = GulagCraftMod.countLaborDays(sp);
			ServerPlayNetworking.send(sp, new OpenShopPayload(labor));
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
