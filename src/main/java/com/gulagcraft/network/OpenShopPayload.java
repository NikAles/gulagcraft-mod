package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenShopPayload(int laborDays) implements CustomPayload {
	public static final Id<OpenShopPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "open_shop"));
	public static final PacketCodec<RegistryByteBuf, OpenShopPayload> CODEC =
			PacketCodec.tuple(PacketCodecs.VAR_INT, OpenShopPayload::laborDays, OpenShopPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
