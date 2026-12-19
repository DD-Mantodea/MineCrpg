package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TurnEndPayload() implements CustomPacketPayload {
    public static final TurnEndPayload INSTANCE = new TurnEndPayload();

    public static final CustomPacketPayload.Type<TurnEndPayload> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "end_turn"));

    public static final StreamCodec<FriendlyByteBuf, TurnEndPayload> STREAM_CODEC =
        StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
