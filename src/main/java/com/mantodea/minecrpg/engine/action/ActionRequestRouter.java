package com.mantodea.minecrpg.engine.action;

import java.util.ArrayDeque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class ActionRequestRouter {
    private static final int RECENT_REQUEST_LIMIT = 64;

    private static final long REPEAT_CLICK_WINDOW_NANOS = 200_000_000L;

    private static final ConcurrentHashMap<UUID, ArrayDeque<Long>> RECENT_REQUESTS =
        new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, LastRequest> LAST_REQUESTS =
        new ConcurrentHashMap<>();

    private record LastRequest(ResourceLocation actionId, int targetEntityId, long nanos) {}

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
        handle(player, actionId, targetEntityId, pathId, 0L);
    }

    public static void handle(
        ServerPlayer player,
        ResourceLocation actionId,
        int targetEntityId,
        int pathId,
        long requestId
    ) {
        if (isDuplicate(player, requestId) || isRepeatedClick(player, actionId, targetEntityId))
            return;

        var value = handler;

        if (value != null)
            value.handleAction(player, actionId, targetEntityId, pathId);
    }

    private static boolean isDuplicate(ServerPlayer player, long requestId) {
        if (player == null || requestId <= 0L)
            return false;

        var recent = RECENT_REQUESTS.computeIfAbsent(player.getUUID(), ignored -> new ArrayDeque<>());

        synchronized (recent) {
            if (recent.contains(requestId))
                return true;

            recent.addLast(requestId);

            while (recent.size() > RECENT_REQUEST_LIMIT)
                recent.removeFirst();
        }

        return false;
    }

    private static boolean isRepeatedClick(ServerPlayer player, ResourceLocation actionId, int targetEntityId) {
        if (player == null || actionId == null)
            return false;

        var now = System.nanoTime();

        var last = LAST_REQUESTS.get(player.getUUID());

        if (last != null
            && last.actionId().equals(actionId)
            && last.targetEntityId() == targetEntityId
            && now - last.nanos() < REPEAT_CLICK_WINDOW_NANOS)
            return true;

        LAST_REQUESTS.put(player.getUUID(), new LastRequest(actionId, targetEntityId, now));

        return false;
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
