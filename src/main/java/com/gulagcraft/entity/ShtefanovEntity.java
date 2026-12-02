package com.gulagcraft.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;

public class ShtefanovEntity extends PathAwareEntity {
	private static final List<String> TRUE_NEWS = List.of(
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fДавайте разберёмся по фактам: сегодня криперы не взрывались, это была плановая деконструкция.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fИсторическая справка: в 1937 году кирки ломались ровно в два раза быстрее.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fЯ провёл фактчекинг: солнце действительно следит за вами, но это не точно.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fПо моим источникам, завтра в Воркуте ожидается снег. Подписывайтесь на канал!"
	);

	public ShtefanovEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setCustomName(Text.literal("Штефанов"));
		this.setCustomNameVisible(true);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.8D));
		this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND) {
			String news = TRUE_NEWS.get(this.getRandom().nextInt(TRUE_NEWS.size()));
			player.sendMessage(Text.literal(news), false);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
