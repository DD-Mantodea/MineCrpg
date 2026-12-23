package com.mantodea.minecrpg.engine.turn;

import java.util.List;
import java.util.UUID;

public final class TurnSessionStore {
    private static volatile TurnSessionProvider provider;

    private TurnSessionStore() {}

    public static void register(TurnSessionProvider value) {
        if (value == null)
            throw new IllegalArgumentException("turn session provider is required");
        if (provider != null)
            throw new IllegalStateException("turn session provider is already registered");

        provider = value;
    }

    public static TurnSession<?> forPlayer(UUID playerId) {
        var value = provider;
        return value == null ? null : value.forPlayer(playerId);
    }

    public static TurnSession<?> forCharacter(String characterId) {
        var value = provider;
        return value == null ? null : value.forCharacter(characterId);
    }

    public static boolean isActive() {
        var value = provider;
        return value != null && value.isActive();
    }

    public static List<TurnSession<?>> sessions() {
        var value = provider;
        return value == null ? List.of() : value.sessions();
    }

    public static void reset() {
        var value = provider;
        if (value instanceof TurnSessionResettable resettable)
            resettable.reset();
    }
}
