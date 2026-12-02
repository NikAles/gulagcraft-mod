package com.gulagcraft.item;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.block.ModBlocks;
import com.gulagcraft.entity.ModEntities;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
	public static final Item CARRY_SLEEPER = register("carry_sleeper", new Item(new Item.Settings().maxCount(1)));
	public static final Item CARRY_RAIL = register("carry_rail", new Item(new Item.Settings().maxCount(1)));
	public static final Item CARRY_NAILS = register("carry_nails", new Item(new Item.Settings().maxCount(1)));
	public static final Item TRACK_HAMMER = register("track_hammer", new Item(new Item.Settings().maxCount(1)));
	public static final Item TRACK_WRENCH = register("track_wrench", new Item(new Item.Settings().maxCount(1)));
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

	public static final FoodComponent DOCTOR_SAUSAGE_FOOD = new FoodComponent.Builder()
			.nutrition(8)
			.saturationModifier(0.8f)
			.statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0), 1.0f)
			.build();

	public static final FoodComponent CANNED_SPRATS_FOOD = new FoodComponent.Builder()
			.nutrition(5)
			.saturationModifier(0.5f)
			.statusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600, 0), 1.0f)
			.build();

	public static final FoodComponent VODKA_FOOD = new FoodComponent.Builder()
			.nutrition(2)
			.saturationModifier(0.2f)
			.alwaysEdible()
			.statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 1), 1.0f)
			.statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 1), 1.0f)
			.statusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 1), 1.0f)
			.build();

	public static final Item BALANDA = register("balanda",
			new Item(new Item.Settings().food(BALANDA_FOOD).maxCount(16)));

	public static final Item CHIFIR = register("chifir",
			new Item(new Item.Settings().food(CHIFIR_FOOD).maxCount(16)));

	public static final Item DOCTOR_SAUSAGE = register("doctor_sausage",
			new Item(new Item.Settings().food(DOCTOR_SAUSAGE_FOOD).maxCount(16)));

	public static final Item CANNED_SPRATS = register("canned_sprats",
			new Item(new Item.Settings().food(CANNED_SPRATS_FOOD).maxCount(16)));

	public static final Item VODKA_BOTTLE = register("vodka_bottle",
			new Item(new Item.Settings().food(VODKA_FOOD).maxCount(16)));

	public static final Item GULAG_PICKAXE = register("gulag_pickaxe",
			new PickaxeItem(ToolMaterials.IRON, new Item.Settings()
					.attributeModifiers(PickaxeItem.createAttributeModifiers(ToolMaterials.IRON, 1, -2.8f))));

	public static final Item GUARD_BATON = register("guard_baton",
			new GuardBatonItem(new Item.Settings()
					.attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 2, -2.2f))));

	public static final Item HANDCUFFS = register("handcuffs",
			new HandcuffsItem(new Item.Settings().maxCount(16)));

	public static final Item BELOMOR_PACK = register("belomor_pack",
			new BelomorPackItem(new Item.Settings().maxCount(16)));

	public static final Item SOVIET_RADIO = register("soviet_radio",
			new SovietRadioItem(new Item.Settings().maxCount(1)));

	public static final Item RED_STAR_MEDAL = register("red_star_medal",
			new RedStarMedalItem(new Item.Settings().maxCount(1)));

	public static final Item VORKUTA_TICKET = register("vorkuta_ticket",
			new VorkutaTicketItem(new Item.Settings().maxCount(16)));

	public static final Item COLLECTIVIZATION_DECREE = register("collectivization_decree",
			new CollectivizationDecreeItem(new Item.Settings().maxCount(16)));

	public static final Item LEAFLET = register("leaflet",
			new LeafletItem(new Item.Settings().maxCount(16)));

	public static final Item SOVIET_ICE_CREAM = register("soviet_ice_cream",
			new SovietIceCreamItem(new Item.Settings()
					.food(new FoodComponent.Builder().nutrition(3).saturationModifier(0.3f).alwaysEdible().build())
					.maxCount(16)));

	public static final Item FOOD_COUPON = register("food_coupon",
			new FoodCouponItem(new Item.Settings().maxCount(32)));

	public static final Item LABOR_DAY = register("labor_day",
			new Item(new Item.Settings().maxCount(64)));

	public static final Item USHANKA_HAT = register("ushanka_hat",
			new ArmorItem(ModArmorMaterials.GULAG_CLOTH, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(180)));

	public static final Item PRISON_ROBE = register("prison_robe",
			new ArmorItem(ModArmorMaterials.GULAG_CLOTH, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxDamage(240)));

	public static final Item SHTEFANOV_SPAWN_EGG = register("shtefanov_spawn_egg",
			new SpawnEggItem(ModEntities.SHTEFANOV, 0x2D323C, 0xE1BEA5, new Item.Settings()));

	public static final Item WARDEN_GUARD_SPAWN_EGG = register("warden_guard_spawn_egg",
			new SpawnEggItem(ModEntities.WARDEN_GUARD, 0x3E4636, 0xB52020, new Item.Settings()));

	public static final Item PRISONER_SPAWN_EGG = register("prisoner_spawn_egg",
			new SpawnEggItem(ModEntities.PRISONER, 0x454A54, 0xC8C8CC, new Item.Settings()));

	public static final Item CAMP_VENDOR_SPAWN_EGG = register("camp_vendor_spawn_egg",
			new SpawnEggItem(ModEntities.CAMP_VENDOR, 0x5A4834, 0xE0C880, new Item.Settings()));

	public static final Item PROPAGANDA_SPEAKER = register("propaganda_speaker",
			new BlockItem(ModBlocks.PROPAGANDA_SPEAKER, new Item.Settings()));

	public static final Item MONUMENT_BLOCK = register("monument_block",
			new BlockItem(ModBlocks.MONUMENT_BLOCK, new Item.Settings()));

	public static final Item BARBED_WIRE = register("barbed_wire",
			new BlockItem(ModBlocks.BARBED_WIRE, new Item.Settings()));

	public static final Item BILLBOARD_CORE = register("billboard_core",
			new BlockItem(ModBlocks.BILLBOARD_CORE, new Item.Settings()));

	public static final Item GULAG_CASINO = register("gulag_casino",
			new BlockItem(ModBlocks.GULAG_CASINO, new Item.Settings()));

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(GulagCraftMod.MOD_ID, name), item);
	}

	public static void initialize() {
	}
}
