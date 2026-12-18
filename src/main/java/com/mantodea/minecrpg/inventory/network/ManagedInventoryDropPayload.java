package com.mantodea.minecrpg.inventory.network;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ManagedInventoryDropPayload(int slot) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ManagedInventoryDropPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "managed_inventory_drop")
    );

    public static final StreamCodec<FriendlyByteBuf, ManagedInventoryDropPayload> STREAM_CODEC =
        StreamCodec.ofMember(ManagedInventoryDropPayload::write, ManagedInventoryDropPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeInt(slot);
    }

    private static ManagedInventoryDropPayload read(FriendlyByteBuf buffer) {
        return new ManagedInventoryDropPayload(buffer.readInt());
    }
}
