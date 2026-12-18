package com.mantodea.minecrpg.inventory.network;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ManagedInventorySyncPayload(CompoundTag data) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ManagedInventorySyncPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "managed_inventory_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, ManagedInventorySyncPayload> STREAM_CODEC =
        StreamCodec.ofMember(ManagedInventorySyncPayload::write, ManagedInventorySyncPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeNbt(data);
    }

    private static ManagedInventorySyncPayload read(FriendlyByteBuf buffer) {
        return new ManagedInventorySyncPayload(buffer.readNbt());
    }
}
