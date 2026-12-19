package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TurnModePayload(boolean active) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TurnModePayload> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "turn_mode"));

    public static final StreamCodec<FriendlyByteBuf, TurnModePayload> STREAM_CODEC =
        StreamCodec.ofMember(TurnModePayload::write, TurnModePayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(active);
    }

    private static TurnModePayload read(FriendlyByteBuf buffer) {
        return new TurnModePayload(buffer.readBoolean());
    }
}
