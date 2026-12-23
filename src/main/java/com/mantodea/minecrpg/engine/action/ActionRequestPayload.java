package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ActionRequestPayload(ResourceLocation actionId, int targetEntityId, int pathId, long requestId)
    implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ActionRequestPayload> TYPE =
        new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "action_request")
        );

    public static final StreamCodec<FriendlyByteBuf, ActionRequestPayload> STREAM_CODEC =
        StreamCodec.ofMember(ActionRequestPayload::write, ActionRequestPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(actionId);
        buffer.writeInt(targetEntityId);
        buffer.writeInt(pathId);
        buffer.writeLong(requestId);
    }

    private static ActionRequestPayload read(FriendlyByteBuf buffer) {
        return new ActionRequestPayload(
            buffer.readResourceLocation(),
            buffer.readInt(),
            buffer.readInt(),
            buffer.readLong()
        );
    }
}
