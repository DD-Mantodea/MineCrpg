package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TurnMovementPayload(double cost) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TurnMovementPayload> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "turn_movement"));

    public static final StreamCodec<FriendlyByteBuf, TurnMovementPayload> STREAM_CODEC =
        StreamCodec.ofMember(TurnMovementPayload::write, TurnMovementPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(cost);
    }

    private static TurnMovementPayload read(FriendlyByteBuf buffer) {
        return new TurnMovementPayload(buffer.readDouble());
    }
}
