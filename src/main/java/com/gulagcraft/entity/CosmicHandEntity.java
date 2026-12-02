package com.gulagcraft.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class CosmicHandEntity extends Entity {
	private boolean slapped = false;

	public CosmicHandEntity(EntityType<?> type, World world) {
		super(type, world);
		this.noClip = true;
		this.ignoreCameraFrustum = true;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		this.slapped = nbt.getBoolean("Slapped");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putBoolean("Slapped", this.slapped);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.age < 18) {
			// Падает с космоса вниз
			this.setPosition(this.getX(), this.getY() - 1.5, this.getZ());
		} else if (this.age == 18 && !this.slapped) {
			this.slapped = true;
			if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld) {
				serverWorld.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.MASTER, 2.5f, 0.7f);
				serverWorld.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.MASTER, 2.5f, 0.5f);
				serverWorld.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 2, 0.5, 0.2, 0.5, 0.0);

				List<PlayerEntity> targets = serverWorld.getEntitiesByClass(
						PlayerEntity.class,
						new Box(this.getX() - 5, this.getY() - 5, this.getZ() - 5, this.getX() + 5, this.getY() + 6, this.getZ() + 5),
						p -> true
				);
				for (PlayerEntity p : targets) {
					p.damage(serverWorld.getDamageSources().fall(), 6.0f);
					p.addVelocity(0.0, 1.35, 0.0);
					p.velocityModified = true;
					p.sendMessage(Text.literal("§4§l✋ [КОСМИЧЕСКИЙ ШЛЕПОК] §fПолучай за азартные игры!"), false);
				}
			}
		} else if (this.age > 24) {
			// Улетает обратно в космос
			this.setPosition(this.getX(), this.getY() + 1.8, this.getZ());
			if (!this.getWorld().isClient && this.age >= 50) {
				this.discard();
			}
		}
	}
}
