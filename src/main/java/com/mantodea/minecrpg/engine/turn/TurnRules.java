package com.mantodea.minecrpg.engine.turn;

public final class TurnRules {
    private static final TurnRulesProvider DEFAULT = new TurnRulesProvider() {
        @Override
        public double defaultMovement() {
            return 9.0;
        }

        @Override
        public int exitCooldownTicks() {
            return 120;
        }

        @Override
        public double localTurnRadius() {
            return 18.0;
        }

        @Override
        public int baseMajorActions() {
            return 1;
        }

        @Override
        public int baseMinorActions() {
            return 1;
        }
    };

    private static volatile TurnRulesProvider provider = DEFAULT;

    private TurnRules() {}

    public static void register(TurnRulesProvider value) {
        if (value != null)
            provider = value;
    }

    public static TurnRulesProvider provider() {
        return provider;
    }

    public static double defaultMovement() {
        return provider.defaultMovement();
    }

    public static int exitCooldownTicks() {
        return provider.exitCooldownTicks();
    }

    public static double localTurnRadius() {
        return provider.localTurnRadius();
    }

    public static int baseMajorActions() {
        return provider.baseMajorActions();
    }

    public static int baseMinorActions() {
        return provider.baseMinorActions();
    }
}
