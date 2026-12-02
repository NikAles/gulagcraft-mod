package com.gulagcraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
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

			// Собираем все предметы из основных инвентарей игроков (кроме самого декрета)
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

			// Делим поровну между всеми игроками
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
