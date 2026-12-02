package com.gulagcraft.entity;

import com.gulagcraft.network.OpenShtefanovPayload;
import com.gulagcraft.world.GulagCampState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ShtefanovEntity extends PathAwareEntity {
	public ShtefanovEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setCustomName(Text.literal("§bШтефанов (Диалог/Квесты)"));
		this.setCustomNameVisible(true);
	}

	@Override
	public void tick() {
		super.tick();
		CampWorkerRoutine.tick(this);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.75D));
		this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24);
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
			GulagCampState camp = GulagCampState.getServerState(sp.getServer().getOverworld());
			int stage = camp.storyStage >= 6 && camp.getQuestStage(sp.getUuid()) >= 5 ? 7 : camp.storyStage;
			if (stage == 6 && camp.getQuestStage(sp.getUuid()) < 4) camp.setQuestStage(sp.getUuid(), 4);
			ServerPlayNetworking.send(sp, new OpenShtefanovPayload(stage));
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
