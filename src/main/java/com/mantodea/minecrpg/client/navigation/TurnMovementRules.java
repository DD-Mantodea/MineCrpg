package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.engine.turn.TurnClientStateStore;
import com.mantodea.minecrpg.navigation.query.Path3D;

public final class TurnMovementRules {
    private TurnMovementRules() {}

    public static boolean isTurnModeActive() {
        return TurnClientStateStore.isTurnModeActive();
    }

    public static double remainingMovement() {
        return TurnClientStateStore.remainingMovement();
    }

    public static boolean isLocalPlayerTurn() {
        return TurnClientStateStore.isLocalPlayerTurn();
    }

    public static boolean exceedsMovementLimit(Path3D path) {
        return isTurnModeActive() && PathCost.movementCost(path) > remainingMovement();
    }
}
