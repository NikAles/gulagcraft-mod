package com.gulagcraft.block;

import com.gulagcraft.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class GulagCasinoBlock extends Block {
	public GulagCasinoBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient) return ActionResult.SUCCESS;
		if (player.getItemCooldownManager().isCoolingDown(ModItems.GULAG_CASINO)) {
			return ActionResult.PASS;
		}
		player.getItemCooldownManager().set(ModItems.GULAG_CASINO, 30);

		world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), SoundCategory.BLOCKS, 1.0f, 1.2f);

		int roll = world.random.nextInt(100);
		if (roll < 25) {
			// Выигрыш (25%)
			player.sendMessage(Text.literal("§6§l[КАЗИНО «ТРИ ТОПОРА»] §a[ ★ | ★ | ★ ] ДЖЕКПОТ!"), false);
			world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.0f);

			ItemStack[] prizes = {
					new ItemStack(Items.DIAMOND, 2),
					new ItemStack(ModItems.RED_STAR_MEDAL, 1),
					new ItemStack(ModItems.DOCTOR_SAUSAGE, 2),
					new ItemStack(ModItems.CANNED_SPRATS, 2),
					new ItemStack(ModItems.VODKA_BOTTLE, 1)
			};
			ItemStack prize = prizes[world.random.nextInt(prizes.length)];
			if (!player.getInventory().insertStack(prize)) {
				player.dropItem(prize, false);
			}
			player.sendMessage(Text.literal("§eВыигрыш: §f" + prize.getName().getString() + " x" + prize.getCount()), false);
		} else {
			// Проигрыш и суровое наказание (75%)
			player.sendMessage(Text.literal("§4§l[КАЗИНО «ТРИ ТОПОРА»] §c[ 💀 | ⛏ | 💀 ] ПРОИГРЫШ! Наказание приводится в исполнение..."), false);
			int punishment = world.random.nextInt(5);
			switch (punishment) {
				case 0 -> {
					// Конфискация случайного стака
					List<Integer> slots = new ArrayList<>();
					for (int i = 0; i < player.getInventory().main.size(); i++) {
						if (!player.getInventory().main.get(i).isEmpty()) slots.add(i);
					}
					if (!slots.isEmpty()) {
						int slot = slots.get(world.random.nextInt(slots.size()));
						ItemStack taken = player.getInventory().main.get(slot);
						int amt = Math.max(1, taken.getCount() / 2);
						String itemName = taken.getName().getString();
						taken.decrement(amt);
						player.sendMessage(Text.literal("§c[НАКАЗАНИЕ: КОНФИСКАЦИЯ] §fСудебный пристав изъял: " + itemName + " x" + amt), false);
					} else {
						player.damage(world.getDamageSources().magic(), 4.0f);
						player.sendMessage(Text.literal("§c[НАКАЗАНИЕ: ШТРАФ ЗДОРОВЬЕМ] §fВ карманах пусто — платите здоровьем!"), false);
					}
					world.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.BLOCKS, 1.2f, 0.7f);
				}
				case 1 -> {
					// Удар током по проводам
					player.damage(world.getDamageSources().lightningBolt(), 6.0f);
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 0));
					world.playSound(null, pos, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 1.5f, 0.8f);
					player.sendMessage(Text.literal("§c[НАКАЗАНИЕ: УДАР ТОКОМ] §fЗа неуплату долга подано напряжение 380 вольт!"), false);
				}
				case 2 -> {
					// Ссылка в Воркуту
					if (world instanceof ServerWorld serverWorld) {
						int tx = player.getBlockX() + (world.random.nextBoolean() ? 180 : -180);
						int tz = player.getBlockZ() + (world.random.nextBoolean() ? 180 : -180);
						serverWorld.getChunk(tx >> 4, tz >> 4);
						int ty = serverWorld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz);
						BlockPos land = new BlockPos(tx, ty, tz);
						if (serverWorld.getBlockState(land.down()).isLiquid() || serverWorld.getBlockState(land.down()).isAir()) {
							serverWorld.setBlockState(land.down(), Blocks.PACKED_ICE.getDefaultState(), 3);
						}
						player.requestTeleport(tx + 0.5, ty + 0.5, tz + 0.5);
						SnowGolemEntity g = EntityType.SNOW_GOLEM.create(serverWorld);
						if (g != null) {
							g.refreshPositionAndAngles(tx + 1.5, ty + 0.5, tz, 0, 0);
							g.setCustomName(Text.literal("§cКоллектор"));
							g.setCustomNameVisible(true);
							serverWorld.spawnEntity(g);
						}
						world.playSound(null, land, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.5f, 0.5f);
						player.sendMessage(Text.literal("§c[НАКАЗАНИЕ: ССЫЛКА] §fЗа долги перед казино вы этапированы в Воркуту!"), false);
					}
				}
				case 3 -> {
					// Принудительная трудотерапия
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 400, 2));
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 300, 1));
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 160, 0));
					world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 1.2f, 0.4f);
					player.sendMessage(Text.literal("§c[НАКАЗАНИЕ: ТРУДОТЕРАПИЯ] §fКаторжные работы на месяц без выходных!"), false);
				}
				default -> {
					// Облава охраны казино
					if (world instanceof ServerWorld serverWorld) {
						for (int i = 0; i < 2; i++) {
							ZombieEntity guard = EntityType.ZOMBIE.create(serverWorld);
							if (guard != null) {
								guard.refreshPositionAndAngles(pos.getX() + (i == 0 ? 2 : -2), pos.getY() + 1, pos.getZ(), 0, 0);
								guard.setCustomName(Text.literal("§cОхранник казино"));
								guard.setCustomNameVisible(true);
								guard.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.USHANKA_HAT));
								guard.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GUARD_BATON));
								serverWorld.spawnEntity(guard);
							}
						}
						world.playSound(null, pos, SoundEvents.ENTITY_ZOMBIE_AMBIENT, SoundCategory.HOSTILE, 1.5f, 0.6f);
						player.sendMessage(Text.literal("§c[НАКАЗАНИЕ: ОБЛАВА] §fОхрана уже вышла за вашим проигрышем!"), false);
					}
				}
			}
		}

		return ActionResult.SUCCESS;
	}
}
