package com.gulagcraft.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
	@Shadow private static float red;
	@Shadow private static float green;
	@Shadow private static float blue;

	@Inject(method = "render", at = @At("TAIL"))
	private static void gulagcraft$gloomyFog(Camera camera, float tickDelta, ClientWorld world, int viewDistance, float skyDarkness, CallbackInfo ci) {
		// Мрачный серый оттенок неба и тумана
		float gray = (red * 0.299f + green * 0.587f + blue * 0.114f) * 0.65f;
		red = gray;
		green = gray;
		blue = gray * 1.05f;
		RenderSystem.clearColor(red, green, blue, 0.0f);
	}
}
