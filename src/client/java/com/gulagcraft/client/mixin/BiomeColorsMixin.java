package com.gulagcraft.client.mixin;

import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeColors.class)
public class BiomeColorsMixin {
	private static int toBleakGray(int rgb, float brightness, boolean water) {
		int r = (rgb >> 16) & 0xFF;
		int g = (rgb >> 8) & 0xFF;
		int b = rgb & 0xFF;
		float lum = (r * 0.299f + g * 0.587f + b * 0.114f) * brightness;
		int nr = Math.min(255, Math.max(12, (int) (lum * (water ? 0.85f : 0.96f))));
		int ng = Math.min(255, Math.max(12, (int) (lum * (water ? 0.90f : 0.96f))));
		int nb = Math.min(255, Math.max(15, (int) (lum * (water ? 1.05f : 1.0f))));
		return (nr << 16) | (ng << 8) | nb;
	}

	@Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
	private static void gulagcraft$bleakGrass(BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(toBleakGray(cir.getReturnValue(), 0.42f, false));
	}

	@Inject(method = "getFoliageColor", at = @At("RETURN"), cancellable = true)
	private static void gulagcraft$bleakFoliage(BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(toBleakGray(cir.getReturnValue(), 0.38f, false));
	}

	@Inject(method = "getWaterColor", at = @At("RETURN"), cancellable = true)
	private static void gulagcraft$bleakWater(BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(toBleakGray(cir.getReturnValue(), 0.35f, true));
	}
}
