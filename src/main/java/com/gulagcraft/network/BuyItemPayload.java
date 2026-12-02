package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record BuyItemPayload(int itemIndex) implements CustomPayload {
	public static final Id<BuyItemPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "buy_item"));
	public static final PacketCodec<RegistryByteBuf, BuyItemPayload> CODEC =
			PacketCodec.tuple(PacketCodecs.VAR_INT, BuyItemPayload::itemIndex, BuyItemPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
