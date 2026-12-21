package com.mantodea.minecrpg.engine.characterdata;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CharacterDataSyncPayload(String json) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CharacterDataSyncPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "character_data_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, CharacterDataSyncPayload> STREAM_CODEC = StreamCodec.ofMember(
        CharacterDataSyncPayload::write,
        CharacterDataSyncPayload::read
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(json, 1_048_576);
    }

    private static CharacterDataSyncPayload read(FriendlyByteBuf buffer) {
        return new CharacterDataSyncPayload(buffer.readUtf(1_048_576));
    }
}
