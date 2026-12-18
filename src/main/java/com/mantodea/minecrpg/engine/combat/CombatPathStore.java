package com.mantodea.minecrpg.engine.combat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Server-side proof that movement cost came from a path the server calculated.
 * The client only echoes the path id; it never supplies the cost.
 */
public final class CombatPathStore {
    private static final long EXPIRE_NANOS = 30_000_000_000L;

    private static final AtomicInteger NEXT_PATH_ID = new AtomicInteger(1);

    private static final Map<UUID, PendingPath> PENDING = new ConcurrentHashMap<>();

    private CombatPathStore() {}

    public record PendingPath(int pathId, int targetEntityId, int movementCost, long createdAtNanos) {}

    public static PendingPath store(UUID playerId, int targetEntityId, int movementCost) {
        var pending = new PendingPath(
            NEXT_PATH_ID.getAndIncrement(),
            targetEntityId,
            Math.max(0, movementCost),
            System.nanoTime()
        );

        PENDING.put(playerId, pending);
        return pending;
    }

    /**
     * @return movement cost when valid, 0 when no path token was sent, or -1
     *         when the token is stale/mismatched.
     */
    public static int consume(UUID playerId, int targetEntityId, int pathId) {
        if (pathId == 0)
            return 0;

        var pending = PENDING.get(playerId);

        if (pending == null
            || pending.pathId() != pathId
            || pending.targetEntityId() != targetEntityId
            || System.nanoTime() - pending.createdAtNanos() > EXPIRE_NANOS)
            return -1;

        PENDING.remove(playerId, pending);
        return pending.movementCost();
    }

    public static void clear(UUID playerId) {
        PENDING.remove(playerId);
    }
}
