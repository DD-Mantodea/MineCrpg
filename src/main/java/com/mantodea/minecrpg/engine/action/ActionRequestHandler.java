package com.mantodea.minecrpg.engine.action;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public interface ActionRequestHandler {
    void handleAction(ServerPlayer player, ResourceLocation actionId, int targetEntityId, int pathId);

    default boolean isTurnLocked(ServerPlayer player) {
        return false;
    }

    default boolean endTurnOverride(ServerPlayer player) {
        return false;
    }
}
