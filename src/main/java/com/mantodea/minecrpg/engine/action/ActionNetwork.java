package com.mantodea.minecrpg.engine.action;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

import com.mantodea.minecrpg.engine.turn.ServerMovementTracker;
import com.mantodea.minecrpg.engine.turn.TurnModeService;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ActionNetwork {
    private static final AtomicLong NEXT_REQUEST_ID =
        new AtomicLong(ThreadLocalRandom.current().nextLong(1L, Long.MAX_VALUE));

    private ActionNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
            ActionRequestPayload.TYPE,
            ActionRequestPayload.STREAM_CODEC,
            ActionNetwork::handleRequest
        );
        event.registrar("1").playToServer(
            TurnModePayload.TYPE,
            TurnModePayload.STREAM_CODEC,
            ActionNetwork::handleTurnMode
        );
        event.registrar("1").playToServer(
            TurnMovementPayload.TYPE,
            TurnMovementPayload.STREAM_CODEC,
            ActionNetwork::handleSpendMovement
        );
        event.registrar("1").playToServer(
            TurnEndPayload.TYPE,
            TurnEndPayload.STREAM_CODEC,
            ActionNetwork::handleEndTurn
        );
    }

    private static void handleEndTurn(TurnEndPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                if (!ActionRequestRouter.endTurnOverride(player))
                    TurnModeService.endTurn(player);
            }
        });
    }

    public static void requestEndTurn() {
        PacketDistributor.sendToServer(TurnEndPayload.INSTANCE);
    }

    private static void handleTurnMode(TurnModePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!payload.active() && context.player() instanceof ServerPlayer player
                && ActionRequestRouter.isTurnLocked(player))
                return;

            if (payload.active() && context.player() instanceof ServerPlayer player) {
                if (!TurnModeService.isOnCooldown(player.server, player.getUUID()))
                    TurnModeService.enterTurnMode(player);
            } else if (context.player() instanceof ServerPlayer player) {
                TurnModeService.exitTurnMode(player);
            }
        });
    }

    private static void handleSpendMovement(TurnMovementPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;

            var actualDistance = ServerMovementTracker.consumeDistance(player);

            if (actualDistance > 0.0)
                TurnModeService.spendMovement(player.getUUID(), actualDistance);
        });
    }

    public static void requestSpendMovement(double cost) {
        if (cost > 0.0)
            PacketDistributor.sendToServer(new TurnMovementPayload(cost));
    }

    public static void requestTurnMode(boolean active) {
        PacketDistributor.sendToServer(new TurnModePayload(active));
    }

    public static void request(ResourceLocation actionId, int targetEntityId) {
        request(actionId, targetEntityId, 0);
    }

    public static void request(ResourceLocation actionId, int targetEntityId, int pathId) {
        PacketDistributor.sendToServer(new ActionRequestPayload(
            actionId,
            targetEntityId,
            Math.max(0, pathId),
            NEXT_REQUEST_ID.incrementAndGet()
        ));
    }


    private static void handleRequest(ActionRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;

            ActionRequestRouter.handle(
                player,
                payload.actionId(),
                payload.targetEntityId(),
                payload.pathId(),
                payload.requestId()
            );
        });
    }
}
