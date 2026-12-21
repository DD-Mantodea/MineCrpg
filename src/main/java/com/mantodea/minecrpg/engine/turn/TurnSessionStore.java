package com.mantodea.minecrpg.engine.turn;

import java.util.UUID;

public final class TurnSessionStore {
    private static volatile TurnSessionProvider provider;

    private TurnSessionStore() {}

    public static void register(TurnSessionProvider value) {
        if (value == null)
            throw new IllegalArgumentException("turn session provider is required");

        provider = value;
    }

    public static TurnSession forPlayer(UUID playerId) {
        var value = provider;
        return value == null ? null : value.forPlayer(playerId);
    }

    public static TurnSession forCharacter(String characterId) {
        var value = provider;
        return value == null ? null : value.forCharacter(characterId);
    }

    public static boolean isActive() {
        var value = provider;
        return value != null && value.isActive();
    }
}
