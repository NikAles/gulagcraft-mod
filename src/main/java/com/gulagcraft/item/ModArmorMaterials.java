package com.gulagcraft.item;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModArmorMaterials {
	public static final RegistryEntry<ArmorMaterial> GULAG_CLOTH = Registry.registerReference(
			Registries.ARMOR_MATERIAL,
			Identifier.of(GulagCraftMod.MOD_ID, "gulag_cloth"),
			new ArmorMaterial(
					createDefenseMap(),
					12,
					SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
					() -> Ingredient.ofItems(Items.WHITE_WOOL),
					List.of(new ArmorMaterial.Layer(Identifier.of(GulagCraftMod.MOD_ID, "gulag_cloth"))),
					0.0f,
					0.0f
			)
	);

	private static Map<ArmorItem.Type, Integer> createDefenseMap() {
		Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
		map.put(ArmorItem.Type.BOOTS, 1);
		map.put(ArmorItem.Type.LEGGINGS, 3);
		map.put(ArmorItem.Type.CHESTPLATE, 5);
		map.put(ArmorItem.Type.HELMET, 2);
		map.put(ArmorItem.Type.BODY, 4);
		return map;
	}

	public static void initialize() {
	}
}
