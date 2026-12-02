package com.gulagcraft.entity;

import com.gulagcraft.item.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;

public class PrisonerEntity extends PathAwareEntity {
	private static final List<String> QUOTES = List.of(
			"§7[Рабочий] §fСлышь, не стой рядом с Надзирателем — отдубасит!",
			"§7[Рабочий] §fУголь копай или рельсы клади, за это Завхоз выдаёт еду по талонам.",
			"§7[Рабочий] §fВ бараке крыша течёт, нары жёсткие, зато с неба листовки падают.",
			"§7[Рабочий] §fВон там за забором опять танки грохочут...",
			"§7[Рабочий] §fПоговори со Штефановым, он тут среди нас ходит, дело предлагает."
	);

	public PrisonerEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setCustomName(Text.literal("§7Рабочий"));
		this.setCustomNameVisible(false);
		if (!world.isClient && this.getMainHandStack().isEmpty()) {
			this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GULAG_PICKAXE));
		}
	}

	@Override
	public void tick() {
		super.tick();
		CampWorkerRoutine.tick(this);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.7D));
		this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND) {
			player.sendMessage(Text.literal(QUOTES.get(this.getRandom().nextInt(QUOTES.size()))), false);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
