package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record SpinCasinoPayload(BlockPos pos) implements CustomPayload {
	public static final Id<SpinCasinoPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "spin_casino"));
	public static final PacketCodec<RegistryByteBuf, SpinCasinoPayload> CODEC =
			PacketCodec.tuple(BlockPos.PACKET_CODEC, SpinCasinoPayload::pos, SpinCasinoPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
