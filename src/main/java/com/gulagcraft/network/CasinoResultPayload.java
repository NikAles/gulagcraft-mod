package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CasinoResultPayload(int s1, int s2, int s3, boolean won, String message) implements CustomPayload {
	public static final Id<CasinoResultPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "casino_result"));
	public static final PacketCodec<RegistryByteBuf, CasinoResultPayload> CODEC =
			PacketCodec.tuple(
					PacketCodecs.VAR_INT, CasinoResultPayload::s1,
					PacketCodecs.VAR_INT, CasinoResultPayload::s2,
					PacketCodecs.VAR_INT, CasinoResultPayload::s3,
					PacketCodecs.BOOL, CasinoResultPayload::won,
					PacketCodecs.STRING, CasinoResultPayload::message,
					CasinoResultPayload::new
			);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
