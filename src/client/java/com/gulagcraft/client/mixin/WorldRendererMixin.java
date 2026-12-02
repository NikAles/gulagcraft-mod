package com.gulagcraft.client.mixin;

import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
	@Redirect(
			method = "renderSky",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getRainGradient(F)F"),
			require = 0
	)
	private float gulagcraft$alwaysVisibleStalinSky(ClientWorld world, float tickDelta) {
		return 0.0F;
	}
}
