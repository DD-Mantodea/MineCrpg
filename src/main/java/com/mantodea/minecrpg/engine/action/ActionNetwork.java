package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.engine.combat.MinecraftCombatBridge;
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
    }

    public static void request(ResourceLocation actionId, int targetEntityId) {
        request(actionId, targetEntityId, 0);
    }

    public static void request(ResourceLocation actionId, int targetEntityId, int pathId) {
        PacketDistributor.sendToServer(new ActionRequestPayload(actionId, targetEntityId, Math.max(0, pathId)));
    }

    private static void handleRequest(ActionRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;

            var entity = player.level().getEntity(payload.targetEntityId());

            if (!(entity instanceof NpcEntity npc) || !npc.isAlive())
                return;

            if (ActionDefinitions.NORMAL_ATTACK_ID.equals(payload.actionId()))
                MinecraftCombatBridge.requestNormalAttack(player, npc, payload.pathId());
        });
    }
}
