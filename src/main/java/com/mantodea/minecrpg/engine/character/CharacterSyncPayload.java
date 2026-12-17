package com.mantodea.minecrpg.engine.character;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CharacterSyncPayload(String json) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CharacterSyncPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "character_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, CharacterSyncPayload> STREAM_CODEC = StreamCodec.ofMember(
        CharacterSyncPayload::write,
        CharacterSyncPayload::read
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(json, 65536);
    }

    private static CharacterSyncPayload read(FriendlyByteBuf buffer) {
        return new CharacterSyncPayload(buffer.readUtf(65536));
    }
}
