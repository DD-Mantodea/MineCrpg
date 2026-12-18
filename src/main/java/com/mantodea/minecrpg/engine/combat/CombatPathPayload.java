package com.mantodea.minecrpg.engine.combat;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server-calculated approach path. Points are encoded as x/y/z voxel triplets.
 */
public record CombatPathPayload(
    int pathId,
    int targetEntityId,
    int[] points,
    double actionPoints,
    int movementCost
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CombatPathPayload> TYPE =
        new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "combat_path")
        );

    public static final StreamCodec<FriendlyByteBuf, CombatPathPayload> STREAM_CODEC =
        StreamCodec.ofMember(CombatPathPayload::write, CombatPathPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeInt(pathId);
        buffer.writeInt(targetEntityId);
        buffer.writeVarInt(points.length);
        for (var value : points)
            buffer.writeInt(value);
        buffer.writeDouble(actionPoints);
        buffer.writeInt(movementCost);
    }

    private static CombatPathPayload read(FriendlyByteBuf buffer) {
        var pathId = buffer.readInt();
        var targetEntityId = buffer.readInt();
        var count = buffer.readVarInt();
        var points = new int[count];

        for (var index = 0; index < count; index++)
            points[index] = buffer.readInt();

        return new CombatPathPayload(
            pathId,
            targetEntityId,
            points,
            buffer.readDouble(),
            buffer.readInt()
        );
    }
}
