package com.gulagcraft.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;

public class ShtefanovEntity extends PathAwareEntity {
	private static final List<String> TRUE_NEWS = List.of(
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fДавайте разберёмся по фактам: криперы не взрывались, это была плановая деконструкция.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fИсторическая справка: в 1937 году кирки ломались ровно в два раза быстрее.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fЯ провёл фактчекинг: солнце действительно следит за вами, но это не точно.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fПо проверенным источникам, завтра в Воркуте снова будет снег и минус сорок.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fЗамедление редстоуна — это миф? Нет, вот три документа с печатями, давайте изучим!",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fНа самом деле баланда на 80% состоит из воды, а на 20% — из патриотизма.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fПочему у жителей такие большие носы? У меня есть трёхчасовой ролик с разбором источников!",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fСрочное включение: если долго смотреть на закат, можно увидеть проверку благонадёжности.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fПо архивным данным, каждый второй алмаз в этом чанке подлежит национализации.",
			"§a[Штефанов | ПРАВДИВЫЕ НОВОСТИ] §fЯ ни на что не намекаю, но за вашей спиной только что пролетела листовка."
	);

	public ShtefanovEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setCustomName(Text.literal("§bШтефанов"));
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
			this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1.0f, 1.1f);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
