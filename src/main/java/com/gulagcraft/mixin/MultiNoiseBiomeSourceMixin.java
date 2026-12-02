package com.gulagcraft.mixin;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiNoiseBiomeSource.class)
public class MultiNoiseBiomeSourceMixin {
	@Unique
	private RegistryEntry<Biome> gulagcraft$snowyPlains;
	@Unique
	private boolean gulagcraft$checked = false;

	@Inject(method = "getBiome", at = @At("RETURN"), cancellable = true)
	private void gulagcraft$forceSiberiaSnowyPlains(int x, int y, int z, MultiNoiseUtil.MultiNoiseSampler noise, CallbackInfoReturnable<RegistryEntry<Biome>> cir) {
		RegistryEntry<Biome> orig = cir.getReturnValue();
		if (orig == null || orig.matchesKey(BiomeKeys.SNOWY_PLAINS)) return;

		if (orig.matchesKey(BiomeKeys.NETHER_WASTES)
				|| orig.matchesKey(BiomeKeys.CRIMSON_FOREST)
				|| orig.matchesKey(BiomeKeys.WARPED_FOREST)
				|| orig.matchesKey(BiomeKeys.SOUL_SAND_VALLEY)
				|| orig.matchesKey(BiomeKeys.BASALT_DELTAS)) {
			return;
		}

		if (!gulagcraft$checked) {
			gulagcraft$checked = true;
			for (RegistryEntry<Biome> entry : ((BiomeSource) (Object) this).getBiomes()) {
				if (entry.matchesKey(BiomeKeys.SNOWY_PLAINS)) {
					gulagcraft$snowyPlains = entry;
					break;
				}
			}
		}

		if (gulagcraft$snowyPlains != null) {
			cir.setReturnValue(gulagcraft$snowyPlains);
		}
	}
}
