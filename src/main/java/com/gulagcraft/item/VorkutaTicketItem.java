package com.gulagcraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class VorkutaTicketItem extends Item {
	public VorkutaTicketItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && world instanceof ServerWorld serverWorld) {
			int dx = (world.random.nextBoolean() ? 1 : -1) * (300 + world.random.nextInt(300));
			int dz = (world.random.nextBoolean() ? 1 : -1) * (300 + world.random.nextInt(300));
			int targetX = user.getBlockX() + dx;
			int targetZ = user.getBlockZ() + dz;

			serverWorld.getChunk(targetX >> 4, targetZ >> 4);
			int targetY = serverWorld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
			BlockPos landPos = new BlockPos(targetX, targetY, targetZ);

			// Если под ногами вода — ставим ледяную площадку 3x3
			for (int ox = -1; ox <= 1; ox++) {
				for (int oz = -1; oz <= 1; oz++) {
					BlockPos floor = landPos.add(ox, -1, oz);
					if (serverWorld.getBlockState(floor).isLiquid() || serverWorld.getBlockState(floor).isAir()) {
						serverWorld.setBlockState(floor, Blocks.PACKED_ICE.getDefaultState(), 3);
					}
					serverWorld.setBlockState(landPos.add(ox, 0, oz), Blocks.SNOW.getDefaultState(), 3);
				}
			}

			user.requestTeleport(targetX + 0.5, targetY + 0.2, targetZ + 0.5);
			serverWorld.playSound(null, landPos, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 0.7f);
			user.sendMessage(Text.literal("§b[Конвой] §fДобро пожаловать на курорт в Воркуту!"), false);

			for (int i = 0; i < 2; i++) {
				SnowGolemEntity guard = EntityType.SNOW_GOLEM.create(serverWorld);
				if (guard != null) {
					guard.refreshPositionAndAngles(targetX + (i == 0 ? 1.5 : -1.5), targetY + 0.2, targetZ, 0, 0);
					guard.setCustomName(Text.literal("§cКонвоир"));
					guard.setCustomNameVisible(true);
					serverWorld.spawnEntity(guard);
				}
			}

			if (!user.getAbilities().creativeMode) {
				stack.decrement(1);
			}
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
