package com.mantodea.minecrpg.network;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ModTogglePayload(boolean enabled) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ModTogglePayload> TYPE =
        new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "mod_toggle")
        );

    public static final StreamCodec<FriendlyByteBuf, ModTogglePayload> STREAM_CODEC =
        StreamCodec.ofMember(ModTogglePayload::write, ModTogglePayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(enabled);
    }

    private static ModTogglePayload read(FriendlyByteBuf buffer) {
        return new ModTogglePayload(buffer.readBoolean());
    }
}
