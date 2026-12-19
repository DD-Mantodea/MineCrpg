package com.mantodea.minecrpg.animation;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server-to-client code-triggered animation request for any tracked entity.
 */
public record EntityAnimationPayload(
    int entityId,
    String animationType,
    ResourceLocation animationId,
    float speed
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<EntityAnimationPayload> TYPE =
        new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "entity_animation")
        );

    public static final StreamCodec<FriendlyByteBuf, EntityAnimationPayload> STREAM_CODEC =
        StreamCodec.ofMember(EntityAnimationPayload::write, EntityAnimationPayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeInt(entityId);
        buffer.writeUtf(animationType);
        buffer.writeResourceLocation(animationId);
        buffer.writeFloat(speed);
    }

    private static EntityAnimationPayload read(FriendlyByteBuf buffer) {
        return new EntityAnimationPayload(
            buffer.readInt(),
            buffer.readUtf(),
            buffer.readResourceLocation(),
            buffer.readFloat()
        );
    }
}
