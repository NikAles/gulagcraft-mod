package com.gulagcraft.item;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
	public static final FoodComponent BALANDA_FOOD = new FoodComponent.Builder()
			.nutrition(4)
			.saturationModifier(0.3f)
			.statusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0), 0.5f)
			.build();

	public static final FoodComponent CHIFIR_FOOD = new FoodComponent.Builder()
			.nutrition(2)
			.saturationModifier(0.2f)
			.alwaysEdible()
			.statusEffect(new StatusEffectInstance(StatusEffects.HASTE, 400, 1), 1.0f)
			.statusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 1), 1.0f)
			.build();

	public static final Item BALANDA = register("balanda",
			new Item(new Item.Settings().food(BALANDA_FOOD).maxCount(16)));

	public static final Item CHIFIR = register("chifir",
			new Item(new Item.Settings().food(CHIFIR_FOOD).maxCount(16)));

	public static final Item GULAG_PICKAXE = register("gulag_pickaxe",
			new PickaxeItem(ToolMaterials.IRON, new Item.Settings()
					.attributeModifiers(PickaxeItem.createAttributeModifiers(ToolMaterials.IRON, 1, -2.8f))));

	public static final Item VORKUTA_TICKET = register("vorkuta_ticket",
			new VorkutaTicketItem(new Item.Settings().maxCount(16)));

	public static final Item COLLECTIVIZATION_DECREE = register("collectivization_decree",
			new CollectivizationDecreeItem(new Item.Settings().maxCount(16)));

	public static final Item LEAFLET = register("leaflet",
			new LeafletItem(new Item.Settings().maxCount(64)));

	public static final Item SOVIET_ICE_CREAM = register("soviet_ice_cream",
			new SovietIceCreamItem(new Item.Settings()
					.food(new FoodComponent.Builder().nutrition(3).saturationModifier(0.3f).alwaysEdible().build())
					.maxCount(16)));

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(GulagCraftMod.MOD_ID, name), item);
	}

	public static void initialize() {
	}
}
