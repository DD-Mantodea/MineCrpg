package com.mantodea.minecrpg.engine.action;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class ActionRequestRouter {
    private static volatile ActionRequestHandler handler;

    private ActionRequestRouter() {}

    public static void register(ActionRequestHandler value) {
        if (value == null)
            throw new IllegalArgumentException("action request handler is required");
        if (handler != null)
            throw new IllegalStateException("action request handler is already registered");

        handler = value;
    }

    public static void handle(ServerPlayer player, ResourceLocation actionId, int targetEntityId, int pathId) {
        var value = handler;

        if (value != null)
            value.handleAction(player, actionId, targetEntityId, pathId);
    }

    public static boolean isTurnLocked(ServerPlayer player) {
        var value = handler;
        return value != null && value.isTurnLocked(player);
    }

    public static boolean endTurnOverride(ServerPlayer player) {
        var value = handler;
        return value != null && value.endTurnOverride(player);
    }
}
