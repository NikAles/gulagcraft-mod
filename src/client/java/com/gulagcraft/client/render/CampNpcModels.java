package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

/** Registers the four custom meshes with a shared animation rig. */
public final class CampNpcModels {
	public static final EntityModelLayer WORKER = layer("worker");
	public static final EntityModelLayer SHTEFANOV = layer("shtefanov");
	public static final EntityModelLayer VENDOR = layer("vendor");
	public static final EntityModelLayer GUARD = layer("guard");

	private static EntityModelLayer layer(String name) {
		return new EntityModelLayer(Identifier.of(GulagCraftMod.MOD_ID, name), "camp");
	}

	public static void register() {
		EntityModelLayerRegistry.registerModelLayer(WORKER, () -> CampNpcGeometry.bake(0));
		EntityModelLayerRegistry.registerModelLayer(SHTEFANOV, () -> CampNpcGeometry.bake(1));
		EntityModelLayerRegistry.registerModelLayer(VENDOR, () -> CampNpcGeometry.bake(2));
		EntityModelLayerRegistry.registerModelLayer(GUARD, () -> CampNpcGeometry.bake(3));
	}

}
