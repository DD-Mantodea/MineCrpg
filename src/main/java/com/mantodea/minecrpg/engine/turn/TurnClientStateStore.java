package com.mantodea.minecrpg.engine.turn;

public final class TurnClientStateStore {
    private static TurnClientState provider;

    private TurnClientStateStore() {}

    public static void register(TurnClientState value) {
        if (value == null)
            throw new IllegalArgumentException("turn client state provider is required");

        if (provider != null)
            throw new IllegalStateException("turn client state provider is already registered");

        provider = value;
    }

    public static boolean isTurnModeActive() {
        return provider != null && provider.isTurnModeActive();
    }

    public static boolean isLocalPlayerTurn() {
        return provider == null || provider.isLocalPlayerTurn();
    }

    public static double remainingMovement() {
        return provider == null ? Double.POSITIVE_INFINITY : provider.remainingMovement();
    }

    public static void reset() {
        if (provider != null)
            provider.reset();
    }
}
