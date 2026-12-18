package com.mantodea.minecrpg.animation;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sends the vanilla take-item packet. Touch'n Motion (a required client
 * prerequisite) observes this packet and plays its pickup/pocket gesture on
 * top of the EMF player model.
 */
public final class PickupAnimationBackend {
    private PickupAnimationBackend() {}

    public static void play(ServerPlayer player, AnimationContext context) {
        if (context.entityId() < 0 || context.amount() <= 0) {
            MineCrpg.LOGGER.info(
                "[MineCrpg-Anim] pickup backend skipped invalid context={} player={}",
                context,
                player.getName().getString()
            );
            return;
        }

        MineCrpg.LOGGER.info(
            "[MineCrpg-Anim] send take-item packet itemEntityId={} playerEntityId={} amount={}",
            context.entityId(),
            player.getId(),
            context.amount()
        );

        player.connection.send(new ClientboundTakeItemEntityPacket(
            context.entityId(),
            player.getId(),
            context.amount()
        ));
    }
}
