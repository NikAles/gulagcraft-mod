package com.gulagcraft.entity;

import com.gulagcraft.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

public class BomberEntity extends Entity {
	public BomberEntity(EntityType<?> type, World world) {
		super(type, world);
		this.noClip = true;
		this.ignoreCameraFrustum = true;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
	}

	@Override
	public void tick() {
		super.tick();
		var vel = this.getVelocity();
		if (vel.lengthSquared() < 0.01) {
			vel = new net.minecraft.util.math.Vec3d(0.75, 0, 0);
			this.setVelocity(vel);
		}
		this.setPosition(this.getX() + vel.x, this.getY(), this.getZ() + vel.z);

		if (!this.getWorld().isClient) {
			if (this.age == 1 || this.age % 60 == 0) {
				this.getWorld().playSound(null, this.getBlockPos(), ModSounds.BOMBER_FLYBY, SoundCategory.AMBIENT, 3.8f, 0.95f);
			}
			if (this.age >= 150) {
				this.discard();
			}
		}
	}
}
