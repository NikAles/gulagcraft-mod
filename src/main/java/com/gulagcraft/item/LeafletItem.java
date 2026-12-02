package com.gulagcraft.item;

import com.gulagcraft.network.OpenLeafletPayload;
import com.gulagcraft.util.LeafletTexts;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.List;

public class LeafletItem extends Item {
	private static final String KEY_ID = "leaflet_id";

	public LeafletItem(Settings settings) {
		super(settings);
	}

	public static ItemStack createWithRandomText(Random random) {
		ItemStack stack = new ItemStack(ModItems.LEAFLET);
		setTextIndex(stack, random.nextInt(LeafletTexts.count()));
		return stack;
	}

	public static int getOrAssignTextIndex(ItemStack stack, Random random) {
		NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
		if (customData != null && customData.contains(KEY_ID)) {
			return customData.copyNbt().getInt(KEY_ID);
		}
		int idx = random.nextInt(LeafletTexts.count());
		setTextIndex(stack, idx);
		return idx;
	}

	private static void setTextIndex(ItemStack stack, int idx) {
		NbtCompound nbt = new NbtCompound();
		NbtComponent existing = stack.get(DataComponentTypes.CUSTOM_DATA);
		if (existing != null) {
			nbt = existing.copyNbt();
		}
		nbt.putInt(KEY_ID, idx);
		stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
			int idx = getOrAssignTextIndex(stack, world.random);
			world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0f, 1.0f);
			ServerPlayNetworking.send(serverPlayer, new OpenLeafletPayload(idx));
		}
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
		if (customData != null && customData.contains(KEY_ID)) {
			int id = customData.copyNbt().getInt(KEY_ID) + 1;
			tooltip.add(Text.literal("§7Агитлисток №" + id + " (ПКМ — читать)"));
		} else {
			tooltip.add(Text.literal("§7ПКМ — прочитать как книгу"));
		}
	}
}
