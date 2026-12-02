package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenLeafletPayload(int textIndex) implements CustomPayload {
	public static final Id<OpenLeafletPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "open_leaflet"));
	public static final PacketCodec<RegistryByteBuf, OpenLeafletPayload> CODEC =
			PacketCodec.tuple(PacketCodecs.VAR_INT, OpenLeafletPayload::textIndex, OpenLeafletPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
