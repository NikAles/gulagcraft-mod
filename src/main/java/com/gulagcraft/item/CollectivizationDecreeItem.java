package com.gulagcraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CollectivizationDecreeItem extends Item {
	public CollectivizationDecreeItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && world.getServer() != null) {
			MinecraftServer server = world.getServer();
			List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
			int count = players.size();
			if (count == 0) return TypedActionResult.pass(stack);

			if (count == 1) {
				// В одиночной игре забираем половину лишних блоков (где больше 1 шт) в фонд Госплана и сообщаем
				ServerPlayerEntity single = players.get(0);
				int confiscated = 0;
				for (int i = 0; i < single.getInventory().main.size(); i++) {
					ItemStack s = single.getInventory().main.get(i);
					if (!s.isEmpty() && s.getItem() != this && s.getCount() > 1) {
						int tax = s.getCount() / 2;
						s.decrement(tax);
						confiscated += tax;
					}
				}
				world.playSound(null, user.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8f, 0.8f);
				single.sendMessage(Text.literal("§c§l[Госплан] §fИзлишки (" + confiscated + " шт.) изъяты в пользу государства! Для деления между игроками зайдите в сетевую игру."), false);
				return TypedActionResult.success(stack, false);
			}

			Map<Item, Integer> pool = new HashMap<>();
			for (ServerPlayerEntity p : players) {
				for (int i = 0; i < p.getInventory().main.size(); i++) {
					ItemStack s = p.getInventory().main.get(i);
					if (!s.isEmpty() && s.getItem() != this) {
						pool.merge(s.getItem(), s.getCount(), Integer::sum);
						p.getInventory().main.set(i, ItemStack.EMPTY);
					}
				}
			}

			for (Map.Entry<Item, Integer> entry : pool.entrySet()) {
				int perPlayer = entry.getValue() / count;
				if (perPlayer <= 0) continue;
				for (ServerPlayerEntity p : players) {
					int remaining = perPlayer;
					while (remaining > 0) {
						int give = Math.min(remaining, entry.getKey().getMaxCount());
						ItemStack share = new ItemStack(entry.getKey(), give);
						if (!p.getInventory().insertStack(share)) {
							p.dropItem(share, false);
						}
						remaining -= give;
					}
				}
			}

			world.playSound(null, user.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 0.9f);
			server.getPlayerManager().broadcast(
					Text.literal("§c§l[Госплан] §fПроведена коллективизация! Все ресурсы поделены поровну между " + count + " товарищами."),
					false
			);

			if (!user.getAbilities().creativeMode) {
				stack.decrement(1);
			}
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
