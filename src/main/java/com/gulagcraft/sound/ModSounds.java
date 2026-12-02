package com.gulagcraft.sound;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
	public static final Identifier STALIN_SPEECH_ID = Identifier.of(GulagCraftMod.MOD_ID, "stalin_speech");
	public static final SoundEvent STALIN_SPEECH = Registry.register(
			Registries.SOUND_EVENT,
			STALIN_SPEECH_ID,
			SoundEvent.of(STALIN_SPEECH_ID)
	);

	public static void initialize() {
	}
}
