package com.mictlan.rpg;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Aviso del cliente al servidor: "se pulsó la tecla número X". */
public record TeclaPayload(int accion) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<TeclaPayload> TYPE = new CustomPacketPayload.Type<>(MictlanRpg.id("tecla"));
	public static final StreamCodec<RegistryFriendlyByteBuf, TeclaPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, TeclaPayload::accion, TeclaPayload::new);

	@Override
	public CustomPacketPayload.Type<TeclaPayload> type() {
		return TYPE;
	}
}
