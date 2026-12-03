package com.gulagcraft.world;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.item.ModItems;
import com.gulagcraft.util.GulagSchedule;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class CampChores {
	private static final BlockPos KITCHEN = new BlockPos(17, 0, -18);
	private static final BlockPos WORKSHOP = new BlockPos(-17, 0, 17);
	private static final BlockPos WEST_LIGHT = new BlockPos(-10, 0, 20);
	private static final BlockPos EAST_LIGHT = new BlockPos(18, 0, 20);
	private static final Text RELAY = Text.literal("Лагерное реле");
	private static final int WEST_FIXED = 1;
	private static final int EAST_FIXED = 2;
	private static final int KITCHEN_FUELED = 4;
	private static final int KITCHEN_WATER = 8;

	private CampChores() {}

	public static void tick(ServerWorld world, GulagCampState camp) {
		station(world, camp.campCenter.add(KITCHEN), Blocks.SMOKER, "КУХНЯ", "Уголь + 4 снежка", "Сдача и паёк", "Обед / ужин");
		station(world, camp.campCenter.add(WORKSHOP), Blocks.BLAST_FURNACE, "МАСТЕРСКАЯ", "2 самородка", "Обмен на реле", "В рабочую смену");
		station(world, camp.campCenter.add(WEST_LIGHT), Blocks.LODESTONE, "ЗАПАДНЫЙ ПОСТ", "Реле → молоток", "Затем восточный", "В рабочую смену");
		station(world, camp.campCenter.add(EAST_LIGHT), Blocks.LODESTONE, "ВОСТОЧНЫЙ ПОСТ", "Реле → молоток", "Две точки", "В рабочую смену");
		if (world.getTimeOfDay() / 24000 != camp.choreDay) {
			camp.choreDay = world.getTimeOfDay() / 24000;
			camp.choreFlags = 0;
			camp.mealClaims.clear();
			camp.markDirty();
		}
		light(world, camp.campCenter.add(WEST_LIGHT).east(), (camp.choreFlags & WEST_FIXED) != 0);
		light(world, camp.campCenter.add(EAST_LIGHT).east(), (camp.choreFlags & EAST_FIXED) != 0);
	}

	private static void station(ServerWorld world, BlockPos pos, Block block, String title, String first, String second, String third) {
		if (!world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) return;
		if (!world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) return;
		if (world.getBlockState(pos).isReplaceable() && world.getOtherEntities(null, new Box(pos), e -> e.isAlive()).isEmpty())
			world.setBlockState(pos, block.getDefaultState(), 3);
		if (world.getBlockState(pos).isOf(block) && world.getBlockState(pos.up()).isAir())
			CampBuilder.placeSign(world, pos.up(), title, first, second, third);
	}

	private static void light(ServerWorld world, BlockPos pos, boolean on) {
		if (!world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) return;
		var state = world.getBlockState(pos);
		Block light = on ? Blocks.LANTERN : Blocks.SOUL_LANTERN;
		if ((state.isReplaceable() || state.isOf(Blocks.LANTERN) || state.isOf(Blocks.SOUL_LANTERN))
				&& !state.isOf(light) && world.getBlockState(pos.down()).isSolidBlock(world, pos.down()))
			world.setBlockState(pos, light.getDefaultState(), 3);
	}

	public static boolean interact(ServerWorld world, GulagCampState camp, ServerPlayerEntity player, BlockPos pos) {
		if (!camp.campBuilt || player.isSpectator() || camp.getQuestStage(player.getUuid()) >= 5) return false;
		BlockPos offset = pos.subtract(camp.campCenter);
		var state = world.getBlockState(pos);
		var phase = GulagSchedule.getPhase(world.getTimeOfDay());
		if (offset.equals(KITCHEN) && state.isOf(Blocks.SMOKER)) {
			if (phase != GulagSchedule.Phase.LUNCH && phase != GulagSchedule.Phase.DINNER) return say(player, "Кухня открывается на обед и ужин.");
			return kitchen(world, camp, player, pos);
		}
		boolean workshop = offset.equals(WORKSHOP) && state.isOf(Blocks.BLAST_FURNACE);
		int light = offset.equals(WEST_LIGHT) ? WEST_FIXED : offset.equals(EAST_LIGHT) ? EAST_FIXED : 0;
		if (!workshop && (light == 0 || !state.isOf(Blocks.LODESTONE))) return false;
		if (!phase.workShift) return say(player, "Ремонт освещения принимают в рабочую смену.");
		ItemStack held = player.getMainHandStack();
		if (workshop) {
			if ((camp.choreFlags & 3) == 3) return say(player, "Оба фонаря работают. Следующий наряд завтра.");
			if (!held.isOf(Items.IRON_NUGGET) || held.getCount() < 2)
				return say(player, "Нужны 2 железных самородка. Возьми их из общего склада (Shift + ПКМ по ящику шпал).");
			held.decrement(2);
			ItemStack relay = new ItemStack(Items.REDSTONE_TORCH);
			relay.set(DataComponentTypes.CUSTOM_NAME, RELAY);
			player.getInventory().offerOrDrop(relay);
			GulagCraftMod.creditCampChore(world, player);
			return complete(world, player, pos, SoundEvents.BLOCK_ANVIL_USE, "Реле готово. Неси на западный или восточный пост.");
		}
		if ((camp.choreFlags & light) != 0) return say(player, "Этот фонарь уже восстановлен.");
		if (!held.isOf(ModItems.TRACK_HAMMER)) return say(player, "Ударь по посту путевым молотком. Реле из мастерской нужно иметь при себе.");
		if (!consumeRelay(player)) return say(player, "Нужно реле. Мастерская находится под навесом на юго-западе.");
		camp.choreFlags |= light;
		camp.markDirty();
		light(world, pos.east(), true);
		GulagCraftMod.creditCampChore(world, player);
		GulagCraftMod.giveLaborDays(player, 4);
		return complete(world, player, pos, SoundEvents.BLOCK_COPPER_BULB_TURN_ON,
				(camp.choreFlags & 3) == 3 ? "Освещение двора восстановлено. +4 трудодня." : "Пост восстановлен. Проверь второй фонарь. +4 трудодня.");
	}

	private static boolean consumeRelay(ServerPlayerEntity player) {
		for (ItemStack stack : player.getInventory().main) {
			if (!stack.isOf(Items.REDSTONE_TORCH) || !RELAY.equals(stack.get(DataComponentTypes.CUSTOM_NAME))) continue;
			stack.decrement(1);
			return true;
		}
		return false;
	}

	private static boolean kitchen(ServerWorld world, GulagCampState camp, ServerPlayerEntity player, BlockPos pos) {
		int supplies = camp.choreFlags & (KITCHEN_FUELED | KITCHEN_WATER);
		if (supplies == (KITCHEN_FUELED | KITCHEN_WATER)) {
			if (!player.getMainHandStack().isEmpty()) return say(player, "Общая похлёбка готова. ПКМ пустой рукой, чтобы получить паёк.");
			if (!camp.mealClaims.add(player.getUuid())) return say(player, "Ты уже получил дневной паёк.");
			camp.markDirty();
			player.getInventory().offerOrDrop(new ItemStack(ModItems.BALANDA));
			return complete(world, player, pos, SoundEvents.BLOCK_CAMPFIRE_CRACKLE, "Получен дневной паёк.");
		}
		ItemStack held = player.getMainHandStack();
		if ((supplies & KITCHEN_FUELED) == 0 && held.isOf(Items.COAL)) {
			held.decrement(1);
			camp.choreFlags |= KITCHEN_FUELED;
		} else if ((supplies & KITCHEN_WATER) == 0 && held.isOf(Items.SNOWBALL) && held.getCount() >= 4) {
			held.decrement(4);
			camp.choreFlags |= KITCHEN_WATER;
		} else {
			return say(player, supplies == 0 ? "Кухне нужны уголь и 4 снежка. Сдай их по очереди."
					: supplies == KITCHEN_FUELED ? "Уголь уже есть. Принеси 4 снежка." : "Снег уже есть. Принеси 1 уголь.");
		}
		camp.markDirty();
		GulagCraftMod.giveLaborDays(player, 2);
		boolean finished = (camp.choreFlags & (KITCHEN_FUELED | KITCHEN_WATER)) == (KITCHEN_FUELED | KITCHEN_WATER);
		return complete(world, player, pos, SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE,
				finished ? "Похлёбка готова для всех. +2 трудодня." : "Кухня приняла припасы. +2 трудодня.");
	}

	private static boolean complete(ServerWorld world, ServerPlayerEntity player, BlockPos pos, SoundEvent sound, String message) {
		player.swingHand(Hand.MAIN_HAND, true);
		world.playSound(null, pos, sound, SoundCategory.BLOCKS, .9f, .9f);
		world.spawnParticles(ParticleTypes.CLOUD, pos.getX()+.5, pos.getY()+1.05, pos.getZ()+.5, 8, .18, .06, .18, .015);
		return say(player, message);
	}

	private static boolean say(ServerPlayerEntity player, String message) {
		player.sendMessage(Text.literal("§7[ЛАГЕРЬ] §f" + message), true);
		return true;
	}
}
