package com.gulagcraft.entity;

import com.gulagcraft.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MilitaryVehicleEntity extends Entity {
	private static final TrackedData<Boolean> IS_TANK = DataTracker.registerData(MilitaryVehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	public MilitaryVehicleEntity(EntityType<?> type, World world) {
		super(type, world);
		this.noClip = true;
		this.ignoreCameraFrustum = true;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(IS_TANK, true);
	}

	public boolean isTank() {
		return this.dataTracker.get(IS_TANK);
	}

	public void setTank(boolean tank) {
		this.dataTracker.set(IS_TANK, tank);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		this.setTank(nbt.getBoolean("IsTank"));
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putBoolean("IsTank", this.isTank());
	}

	@Override
	public void tick() {
		super.tick();
		Vec3d vel = this.getVelocity();
		if (vel.lengthSquared() < 0.005) {
			vel = new Vec3d(0.35, 0, 0);
			this.setVelocity(vel);
		}
		this.setPosition(this.getX() + vel.x, this.getY(), this.getZ() + vel.z);

		if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld sw) {
			if (this.age % 4 == 0) {
				sw.spawnParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 2.2, this.getZ(), 2, 0.3, 0.2, 0.3, 0.02);
			}
			if (this.age == 1 || this.age % 65 == 0) {
				SoundEvent s = this.isTank() ? ModSounds.TANK_DIESEL : ModSounds.TRUCK_DRIVE;
				sw.playSound(null, this.getBlockPos(), s, SoundCategory.AMBIENT, 3.0f, 1.0f);
			}
			if (this.age >= 200) {
				this.discard();
			}
		}
	}
}
