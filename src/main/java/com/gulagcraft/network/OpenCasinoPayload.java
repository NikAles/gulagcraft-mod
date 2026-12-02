package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record OpenCasinoPayload(BlockPos pos) implements CustomPayload {
	public static final Id<OpenCasinoPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "open_casino"));
	public static final PacketCodec<RegistryByteBuf, OpenCasinoPayload> CODEC =
			PacketCodec.tuple(BlockPos.PACKET_CODEC, OpenCasinoPayload::pos, OpenCasinoPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
