package com.mantodea.minecrpg.engine.ai.combat;

public record CombatAiPacing(
    int reactionTicks,
    int repathTicks,
    int minimumActionWindupTicks,
    int endTurnDelayTicks,
    int approachTimeoutTicks
) {
    public static final CombatAiPacing DEFAULT = new CombatAiPacing(12, 10, 8, 10, 120);

    public CombatAiPacing {
        if (reactionTicks < 0 || repathTicks < 1 || minimumActionWindupTicks < 0
            || endTurnDelayTicks < 0 || approachTimeoutTicks < 1)
            throw new IllegalArgumentException("invalid combat AI pacing");
    }
}
