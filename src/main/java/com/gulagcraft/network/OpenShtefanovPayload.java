package com.gulagcraft.network;

import com.gulagcraft.GulagCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenShtefanovPayload(int questStage) implements CustomPayload {
	public static final Id<OpenShtefanovPayload> ID = new Id<>(Identifier.of(GulagCraftMod.MOD_ID, "open_shtefanov"));
	public static final PacketCodec<RegistryByteBuf, OpenShtefanovPayload> CODEC =
			PacketCodec.tuple(PacketCodecs.VAR_INT, OpenShtefanovPayload::questStage, OpenShtefanovPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
