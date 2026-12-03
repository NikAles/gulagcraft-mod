package com.gulagcraft.sound;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
	public static final SoundEvent STALIN_SPEECH = register("stalin_speech");
	public static final SoundEvent BOMBER_FLYBY = register("bomber_flyby");
	public static final SoundEvent TANK_DIESEL = register("tank_diesel");
	public static final SoundEvent TRUCK_DRIVE = register("truck_drive");
	public static final SoundEvent DISTANT_WAR = register("distant_war");
	public static final SoundEvent DISTANT_WORKERS = register("distant_workers");
	public static final SoundEvent CAMP_WIND = register("camp_wind");
	public static final SoundEvent SOVIET_ANTHEM = register("soviet_anthem");
	public static final SoundEvent INDUSTRIAL_DISTANCE = register("industrial_distance");
	public static final SoundEvent WORKYARD = register("workyard");

	private static SoundEvent register(String name) {
		Identifier id = Identifier.of(GulagCraftMod.MOD_ID, name);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void initialize() {
	}
}
