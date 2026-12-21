package com.mantodea.minecrpg.engine.turn;

public final class TurnRules {
    private static volatile TurnRulesProvider provider;

    private TurnRules() {}

    public static void register(TurnRulesProvider value) {
        if (value == null)
            throw new IllegalArgumentException("turn rules provider is required");

        provider = value;
    }

    public static TurnRulesProvider provider() {
        var value = provider;

        if (value == null)
            throw new IllegalStateException("turn rules provider is not registered");

        return value;
    }

    public static double defaultMovement() {
        return provider().defaultMovement();
    }

    public static int exitCooldownTicks() {
        return provider().exitCooldownTicks();
    }

    public static double localTurnRadius() {
        return provider().localTurnRadius();
    }

    public static int baseMajorActions() {
        return provider().baseMajorActions();
    }

    public static int baseMinorActions() {
        return provider().baseMinorActions();
    }
}
