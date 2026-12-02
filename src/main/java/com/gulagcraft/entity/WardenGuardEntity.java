package com.gulagcraft.entity;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.item.ModItems;
import com.gulagcraft.world.GulagCampState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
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

import java.util.List;
import java.util.UUID;

public class WardenGuardEntity extends PathAwareEntity {
	private UUID supervisedPlayer;
	private long supervisionExpires;
	private UUID bribedPlayer;
	private long bribeExpires;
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

	public boolean isIgnoring(PlayerEntity player) {
		return player.getUuid().equals(bribedPlayer) && this.getWorld().getTime() < bribeExpires;
	}

	public void supervise(PlayerEntity player) {
		supervisedPlayer = player.getUuid();
		supervisionExpires = this.getWorld().getTime() + 300;
		this.setTarget(player);
	}

	public void releaseSupervision(PlayerEntity player) {
		if (player.getUuid().equals(supervisedPlayer)) {
			if (this.getTarget() == player) this.setTarget(null);
			supervisedPlayer = null;
			this.getNavigation().stop();
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient && supervisedPlayer != null && this.getWorld().getTime() >= supervisionExpires) {
			if (this.getTarget() != null && supervisedPlayer.equals(this.getTarget().getUuid())) this.setTarget(null);
			supervisedPlayer = null;
			this.getNavigation().stop();
		}
		if (this.getWorld() instanceof ServerWorld world && world.getRegistryKey() == World.OVERWORLD
				&& this.getTarget() == null && this.age % 300 == 0) {
			GulagCampState camp = GulagCampState.getServerState(world);
			BlockPos base = camp.outpostZ > 0 && this.getBlockPos().isWithinDistance(camp.campCenter.add(15, 0, camp.outpostZ), 30)
					? camp.campCenter.add(15, 0, camp.outpostZ) : camp.campCenter;
			if (camp.campBuilt && this.getBlockPos().isWithinDistance(base, 35)) {
				boolean forward = !base.equals(camp.campCenter);
				int phase = (this.age / 300 + this.getId()) % 3;
				BlockPos target = forward ? (phase == 0 ? camp.campCenter.add(11, 0, camp.railFront - 2) : base.add(phase == 1 ? -4 : 4, 0, 4))
						: camp.campCenter.add(phase == 0 ? -9 : phase == 1 ? 4 : 11, 0, phase == 2 ? -6 : 6);
				this.getNavigation().startMovingTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.8);
			}
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean hit = super.tryAttack(target);
		if (hit && !this.getWorld().isClient && target instanceof PlayerEntity player && player.getUuid().equals(supervisedPlayer)) {
			GulagCraftMod.onSupervisionStrike(player);
			releaseSupervision(player);
			player.sendMessage(Text.literal("§4[Надзиратель] §fЭто предупреждение. Марш к работе!"), false);
		}
		return hit;
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (source.getAttacker() instanceof PlayerEntity attacker && attacker.getUuid().equals(supervisedPlayer)) supervisedPlayer = null;
		return super.damage(source, amount);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && hand == Hand.MAIN_HAND) {
			if (player.getStackInHand(hand).isOf(ModItems.BELOMOR_PACK)) {
				if (this.getTarget() == player && !player.getUuid().equals(supervisedPlayer)) {
					player.sendMessage(Text.literal("§4[Надзиратель] §fПосле драки откупиться не выйдет!"), false);
					return ActionResult.SUCCESS;
				}
				if (isIgnoring(player)) {
					player.sendMessage(Text.literal("§4[Надзиратель] §fЯ тебя пока не вижу. Исчезни."), false);
					return ActionResult.SUCCESS;
				}
				player.getStackInHand(hand).decrement(1);
				bribedPlayer = player.getUuid();
				bribeExpires = this.getWorld().getTime() + 1200;
				releaseSupervision(player);
				GulagCraftMod.onGuardBribe(player);
				player.sendMessage(Text.literal("§4[Надзиратель] §fЛадно. Минуту меня здесь не было. Другим не попадайся."), false);
				return ActionResult.SUCCESS;
			}
			String msg = INSULTS.get(this.getRandom().nextInt(INSULTS.size()));
			player.sendMessage(Text.literal(msg), false);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
