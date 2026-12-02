package com.gulagcraft.client.render;

import com.gulagcraft.GulagCraftMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

/** Extra geometry is attached to the animated vanilla body parts. */
public final class CampNpcModels {
	public static final EntityModelLayer WORKER = layer("worker");
	public static final EntityModelLayer SHTEFANOV = layer("shtefanov");
	public static final EntityModelLayer VENDOR = layer("vendor");
	public static final EntityModelLayer GUARD = layer("guard");

	private static EntityModelLayer layer(String name) {
		return new EntityModelLayer(Identifier.of(GulagCraftMod.MOD_ID, name), "camp");
	}

	public static void register() {
		EntityModelLayerRegistry.registerModelLayer(WORKER, () -> model(0));
		EntityModelLayerRegistry.registerModelLayer(SHTEFANOV, () -> model(1));
		EntityModelLayerRegistry.registerModelLayer(VENDOR, () -> model(2));
		EntityModelLayerRegistry.registerModelLayer(GUARD, () -> model(3));
	}

	private static TexturedModelData model(int kind) {
		ModelData data = PlayerEntityModel.getTexturedModelData(Dilation.NONE, false);
		ModelPartData root = data.getRoot();
		ModelPartData head = root.getChild("head");
		ModelPartData body = root.getChild("body");
		if (kind != 1) {
			head.addChild("cap_top", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -9.2f, -4.5f, 9, 2, 9), ModelTransform.NONE);
			head.addChild("cap_left", ModelPartBuilder.create().uv(0, 0).cuboid(3.6f, -7.5f, -3.8f, 1, 5, 7), ModelTransform.NONE);
			head.addChild("cap_right", ModelPartBuilder.create().uv(0, 0).cuboid(-4.6f, -7.5f, -3.8f, 1, 5, 7), ModelTransform.NONE);
		} else {
			// Keep the photographic face unobscured under a thin knitted cap.
			head.addChild("knit_cap", ModelPartBuilder.create().uv(0, 0).cuboid(-4.25f, -8.5f, -4.25f, 8.5f, 1.5f, 8.5f), ModelTransform.NONE);
		}
		body.addChild("coat_hem", ModelPartBuilder.create().uv(16, 16).cuboid(-4.4f, 8.5f, -2.35f, 8.8f, kind == 3 ? 5 : 3, 4.7f), ModelTransform.NONE);
		body.addChild("collar", ModelPartBuilder.create().uv(16, 16).cuboid(-4.4f, -0.4f, -2.45f, 8.8f, 2, 4.9f), ModelTransform.NONE);
		body.addChild("left_pocket", ModelPartBuilder.create().uv(20, 20).cuboid(0.5f, 5.0f, -2.7f, 3.2f, 3.4f, 0.55f), ModelTransform.NONE);
		body.addChild("right_pocket", ModelPartBuilder.create().uv(20, 20).cuboid(-3.7f, 5.0f, -2.7f, 3.2f, 3.4f, 0.55f), ModelTransform.NONE);
		body.addChild("belt", ModelPartBuilder.create().uv(20, 20).cuboid(-4.55f, 7.5f, -2.55f, 9.1f, 1, 5.1f), ModelTransform.NONE);
		root.getChild("left_leg").addChild("left_boot", ModelPartBuilder.create().uv(0, 16).cuboid(-2.2f, 8.0f, -2.5f, 4.4f, 4, 4.8f), ModelTransform.NONE);
		root.getChild("right_leg").addChild("right_boot", ModelPartBuilder.create().uv(0, 16).cuboid(-2.2f, 8.0f, -2.5f, 4.4f, 4, 4.8f), ModelTransform.NONE);
		root.getChild("left_arm").addChild("left_cuff", ModelPartBuilder.create().uv(40, 16).cuboid(-2.2f, 8, -2.2f, 4.4f, 2.5f, 4.4f), ModelTransform.NONE);
		root.getChild("right_arm").addChild("right_cuff", ModelPartBuilder.create().uv(40, 16).cuboid(-2.2f, 8, -2.2f, 4.4f, 2.5f, 4.4f), ModelTransform.NONE);
		if (kind == 2) body.addChild("apron", ModelPartBuilder.create().uv(16, 20).cuboid(-3.5f, 3, -2.6f, 7, 8, 0.5f), ModelTransform.NONE);
		if (kind == 3) {
			head.addChild("visor", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -7.4f, -6, 9, 1, 2), ModelTransform.NONE);
			body.addChild("guard_strap", ModelPartBuilder.create().uv(20, 20).cuboid(-4.4f, 1.0f, -2.75f, 1.4f, 7, 0.5f), ModelTransform.NONE);
		}
		return TexturedModelData.of(data, 64, 64);
	}
}
