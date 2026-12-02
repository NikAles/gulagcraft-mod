package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ShtefanovResultPayload(int questStage, String message) implements CustomPayload {
	public static final Id<ShtefanovResultPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "shtefanov_result"));
	public static final PacketCodec<RegistryByteBuf, ShtefanovResultPayload> CODEC =
			PacketCodec.tuple(
					PacketCodecs.VAR_INT, ShtefanovResultPayload::questStage,
					PacketCodecs.STRING, ShtefanovResultPayload::message,
					ShtefanovResultPayload::new
			);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
