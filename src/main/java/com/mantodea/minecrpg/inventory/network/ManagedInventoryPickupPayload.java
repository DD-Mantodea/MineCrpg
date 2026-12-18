package com.mantodea.minecrpg.inventory.network;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ManagedInventoryPickupPayload(int entityId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ManagedInventoryPickupPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "managed_inventory_pickup")
    );

    public static final StreamCodec<FriendlyByteBuf, ManagedInventoryPickupPayload> STREAM_CODEC =
        StreamCodec.ofMember(ManagedInventoryPickupPayload::write, ManagedInventoryPickupPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeInt(entityId);
    }

    private static ManagedInventoryPickupPayload read(FriendlyByteBuf buffer) {
        return new ManagedInventoryPickupPayload(buffer.readInt());
    }
}
