package com.gulagcraft.client.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyColorMixin {
	@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
	private void gulagcraft$gloomySky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
		Vec3d orig = cir.getReturnValue();
		double gray = Math.max(0.04, Math.min(0.16, (orig.x * 0.299 + orig.y * 0.587 + orig.z * 0.114) * 0.28));
		cir.setReturnValue(new Vec3d(gray, gray, gray * 1.06));
	}
}
