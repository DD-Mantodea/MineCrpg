package com.mantodea.minecrpg.engine.ai.combat;

import java.util.Locale;

public final class CombatAiTypes {
    private CombatAiTypes() {}

    public enum CombatAiStage {
        INIT,
        COLLECT_ACTIONS,
        EVALUATE_ACTIONS,
        EVALUATE_MOVEMENT,
        EVALUATE_FALLBACK,
        EVALUATE_SEEK,
        FINALIZE_SCORES,
        SELECT,
        COMMIT,
        DONE
    }

    public enum CombatAiActionType {
        NONE,
        CONSUME,
        SPELL,
        FALLBACK,
        SEEK,
        WEAPON_PICKUP,
        USE_ITEM;

        public static CombatAiActionType classify(String kind) {
            if (kind == null)
                return SPELL;

            var value = kind.toLowerCase(Locale.ROOT);
            if (value.contains("fallback"))
                return FALLBACK;
            if (value.contains("seek"))
                return SEEK;
            if (value.contains("pickup"))
                return WEAPON_PICKUP;
            if (value.contains("item"))
                return USE_ITEM;
            if (value.contains("consume"))
                return CONSUME;
            return SPELL;
        }
    }

    public enum CombatAiEvaluationType {
        ZONE,
        MULTI_STRIKE,
        PROJECTILE,
        PROJECTILE_STRIKE,
        RUSH,
        SHOUT,
        STORM,
        TARGET,
        TELEPORTATION,
        WALL,
        THROW;

        public static CombatAiEvaluationType fromName(String name) {
            if (name == null || name.isBlank())
                return TARGET;

            try {
                return valueOf(name.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                return TARGET;
            }
        }
    }

    public static final class CombatAiFlags {
        public static final int CAN_EXECUTE_THIS_TURN = 0x02;
        public static final int HAS_POSITION_SCORE = 0x08;
        public static final int HAS_POSITION = 0x10;
        public static final int CAN_REACH_TARGET = 0x40;
        public static final int MOVEMENT_CALCULATED = 0x100;

        private CombatAiFlags() {}
    }
}
