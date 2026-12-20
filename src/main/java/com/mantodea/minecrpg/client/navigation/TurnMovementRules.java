package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.engine.combat.CombatHudStore;
import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.client.Minecraft;

/**
 * Client-side query helper for the turn-mode movement budget. Combat snapshots
 * provide the exact remaining value; non-combat turn mode uses the base 6.
 */
public final class TurnMovementRules {
    private static final double DEFAULT_MOVEMENT = 9.0;

    private TurnMovementRules() {}

    public static boolean isTurnModeActive() {
        var snapshot = CombatHudStore.get();
        return snapshot != null && snapshot.turnModeActive;
    }

    public static double remainingMovement() {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var snapshot = CombatHudStore.get();

        if (player == null || snapshot == null || !snapshot.turnModeActive)
            return Double.POSITIVE_INFINITY;

        if (snapshot.order != null) {
            for (var entry : snapshot.order) {
                if (entry != null && player.getStringUUID().equals(entry.id))
                    return entry.movementRemaining <= 0.25 ? 0.0 : entry.movementRemaining;
            }
        }

        return DEFAULT_MOVEMENT;
    }

    public static boolean isLocalPlayerTurn() {
        var snapshot = CombatHudStore.get();
        var player = Minecraft.getInstance().player;

        if (player == null || snapshot == null || !snapshot.turnModeActive)
            return true;

        if (snapshot.order != null) {
            for (var entry : snapshot.order) {
                if (entry != null && player.getStringUUID().equals(entry.id))
                    return entry.current;
            }
        }

        return false;
    }

    public static boolean exceedsMovementLimit(Path3D path) {
        return isTurnModeActive() && PathCost.movementCost(path) > remainingMovement();
    }
}
