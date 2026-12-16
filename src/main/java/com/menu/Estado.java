package com.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record Estado(int dia, String hechas, String datos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<Estado> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("menu", "estado"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Estado::dia, ByteBufCodecs.STRING_UTF8, Estado::hechas, ByteBufCodecs.STRING_UTF8, Estado::datos, Estado::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
