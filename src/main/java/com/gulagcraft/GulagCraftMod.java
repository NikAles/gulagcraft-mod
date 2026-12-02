package com.gulagcraft;

import com.gulagcraft.entity.ModEntities;
import com.gulagcraft.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GulagCraftMod implements ModInitializer {
	public static final String MOD_ID = "gulagcraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Map<UUID, Integer> IDLE_TICKS = new HashMap<>();
	private static int leafletTickCounter = 0;

	public static final ItemGroup GULAG_GROUP = Registry.register(
			Registries.ITEM_GROUP,
			Identifier.of(MOD_ID, "gulag_group"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(ModItems.GULAG_PICKAXE))
					.displayName(Text.translatable("itemGroup.gulagcraft.gulag_group"))
					.entries((context, entries) -> {
						entries.add(ModItems.GULAG_PICKAXE);
						entries.add(ModItems.BALANDA);
						entries.add(ModItems.CHIFIR);
						entries.add(ModItems.VORKUTA_TICKET);
						entries.add(ModItems.COLLECTIVIZATION_DECREE);
						entries.add(ModItems.LEAFLET);
						entries.add(ModItems.SOVIET_ICE_CREAM);
					})
					.build()
	);

	@Override
	public void onInitialize() {
		ModItems.initialize();
		ModEntities.initialize();

		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			IDLE_TICKS.put(player.getUuid(), 0);
		});

		// Генерация случайных агитационных стендов с баннерами при загрузке чанков
		ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
			if (world.random.nextInt(35) != 0) return;
			int x = chunk.getPos().getStartX() + 4 + world.random.nextInt(8);
			int z = chunk.getPos().getStartZ() + 4 + world.random.nextInt(8);
			int y = chunk.getHeightmap(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES).get(x & 15, z & 15);
			if (y <= world.getBottomY() + 1) return;

			BlockPos base = new BlockPos(x, y, z);
			if (!world.getBlockState(base.down()).isSolidBlock(world, base.down())) return;

			// Ставим столб с баннером и табличкой
			world.setBlockState(base, Blocks.OAK_FENCE.getDefaultState(), 3);
			world.setBlockState(base.up(), Blocks.OAK_FENCE.getDefaultState(), 3);
			world.setBlockState(base.up(2), Blocks.RED_BANNER.getDefaultState(), 3);

			BlockPos signPos = base.east();
			world.setBlockState(signPos, Blocks.OAK_SIGN.getDefaultState(), 3);
			if (world.getBlockEntity(signPos) instanceof SignBlockEntity sign) {
				SignText text = new SignText()
						.withMessage(0, Text.literal("§4ПОДПИШИ"))
						.withMessage(1, Text.literal("§4КОНТРАКТ!"))
						.withMessage(2, Text.literal("ВЫПЛАТЫ"))
						.withMessage(3, Text.literal("СВОИМ!"));
				sign.setText(text, true);
				sign.markDirty();
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
			for (ServerPlayerEntity player : players) {
				if (player.getMainHandStack().isOf(ModItems.GULAG_PICKAXE)) {
					int ticks = IDLE_TICKS.getOrDefault(player.getUuid(), 0) + 1;
					if (ticks >= 300) {
						IDLE_TICKS.put(player.getUuid(), 0);
						player.sendMessage(Text.literal("§c[Надзиратель] §fЧё встал? Норма сама себя не выполнит!"), false);
						player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
					} else {
						IDLE_TICKS.put(player.getUuid(), ticks);
					}
				} else {
					IDLE_TICKS.put(player.getUuid(), 0);
				}
			}

			// Раз в 30 секунд (600 тиков) с неба падает пропагандистская листовка
			if (!players.isEmpty()) {
				leafletTickCounter++;
				if (leafletTickCounter >= 600) {
					leafletTickCounter = 0;
					ServerPlayerEntity target = players.get(server.getOverworld().random.nextInt(players.size()));
					double dropX = target.getX() + (target.getRandom().nextDouble() - 0.5) * 16.0;
					double dropZ = target.getZ() + (target.getRandom().nextDouble() - 0.5) * 16.0;
					double dropY = target.getY() + 25.0;
					ItemEntity drop = new ItemEntity(target.getWorld(), dropX, dropY, dropZ, new ItemStack(ModItems.LEAFLET));
					target.getWorld().spawnEntity(drop);
				}
			}
		});

		LOGGER.info("GulagCraft initialized!");
	}
}
