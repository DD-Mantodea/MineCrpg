package com.mantodea.minecrpg.animation;

import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.server.level.ServerPlayer;






public final class PickupAnimationBackend {
    private PickupAnimationBackend() {}

    public static void play(ServerPlayer player, AnimationContext context) {
        if (context.entityId() < 0 || context.amount() <= 0)
            return;

        player.connection.send(new ClientboundTakeItemEntityPacket(
            context.entityId(),
            player.getId(),
            context.amount()
        ));
    }
}
