package com.mantodea.minecrpg.engine.combat;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;

/**
 * Turn-mode state independent of combat, including the non-combat movement
 * budget used by free movement.
 */
public final class TurnModeService {
    // D&D default 30 feet is about 9 meters; one Minecraft block is about 1 meter.
    public static final double BASE_MOVEMENT = 9.0;

    private static final double MOVEMENT_EPSILON = 0.25;

    private static volatile boolean active;

    private static final ConcurrentHashMap<UUID, Double> MOVEMENT = new ConcurrentHashMap<>();

    private TurnModeService() {}

    public static boolean isActive() {
        return active;
    }

    public static void setActive(boolean value) {
        active = value;

        if (!value)
            MOVEMENT.clear();
    }

    public static void resetAll(Collection<? extends ServerPlayer> players) {
        MOVEMENT.clear();

        for (var player : players)
            MOVEMENT.put(player.getUUID(), BASE_MOVEMENT);
    }

    public static double remainingMovement(UUID id) {
        var value = MOVEMENT.getOrDefault(id, BASE_MOVEMENT);

        if (value <= MOVEMENT_EPSILON) {
            MOVEMENT.put(id, 0.0);
            return 0.0;
        }

        return value;
    }

    public static boolean spendMovement(UUID id, double cost) {
        if (cost < 0.0)
            return false;

        var current = remainingMovement(id);

        if (current + 1.0E-6 < cost) {
            // The client walked its trimmed path but the continuous charge
            // slightly overshot; the budget is exhausted, not left at a tiny
            // unusable remainder.
            MOVEMENT.put(id, 0.0);
            return false;
        }

        var remaining = Math.max(0.0, current - cost);
        MOVEMENT.put(id, remaining <= MOVEMENT_EPSILON ? 0.0 : remaining);
        return true;
    }
}
