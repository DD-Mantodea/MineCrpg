package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.engine.combat.MinecraftCombatBridge;
import com.mantodea.minecrpg.engine.combat.TurnModeService;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ActionNetwork {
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
                if (MinecraftCombatBridge.isPlayerInCombat(player))
                    MinecraftCombatBridge.endCombatTurn(player);
                else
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
                && MinecraftCombatBridge.isPlayerInCombat(player))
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
            if (context.player() instanceof ServerPlayer player && payload.cost() > 0.0)
                TurnModeService.spendMovement(player.getUUID(), payload.cost());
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
        PacketDistributor.sendToServer(new ActionRequestPayload(actionId, targetEntityId, Math.max(0, pathId)));
    }

    public static void requestEmptyAttack() {
        request(ActionDefinitions.NORMAL_ATTACK_ID, -1, 0);
    }

    private static void handleRequest(ActionRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;

            if (payload.targetEntityId() == -1) {
                if (ActionDefinitions.NORMAL_ATTACK_ID.equals(payload.actionId()))
                    MinecraftCombatBridge.executeEmptyAttack(player);
                return;
            }

            var entity = player.level().getEntity(payload.targetEntityId());

            if (!(entity instanceof NpcEntity npc) || !npc.isAlive())
                return;

            if (ActionDefinitions.NORMAL_ATTACK_ID.equals(payload.actionId()))
                MinecraftCombatBridge.requestNormalAttack(player, npc, payload.pathId());
        });
    }
}
