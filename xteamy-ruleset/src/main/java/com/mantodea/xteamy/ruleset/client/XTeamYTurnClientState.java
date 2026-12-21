package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.engine.turn.TurnClientState;
import com.mantodea.xteamy.ruleset.rules.combat.CombatHudStore;

import net.minecraft.client.Minecraft;

public final class XTeamYTurnClientState implements TurnClientState {
    @Override
    public boolean isTurnModeActive() {
        var snapshot = CombatHudStore.get();
        return snapshot != null && snapshot.turnModeActive;
    }

    @Override
    public boolean isLocalPlayerTurn() {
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

    @Override
    public double remainingMovement() {
        var player = Minecraft.getInstance().player;
        var snapshot = CombatHudStore.get();

        if (player == null || snapshot == null || !snapshot.turnModeActive)
            return Double.POSITIVE_INFINITY;

        if (snapshot.order != null) {
            for (var entry : snapshot.order) {
                if (entry != null && player.getStringUUID().equals(entry.id))
                    return entry.movementRemaining <= 0.25 ? 0.0 : entry.movementRemaining;
            }
        }

        return Double.POSITIVE_INFINITY;
    }

    @Override
    public void reset() {
        CombatHudStore.clear();
    }
}
