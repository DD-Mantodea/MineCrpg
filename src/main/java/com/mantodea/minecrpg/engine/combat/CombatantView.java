package com.mantodea.minecrpg.engine.combat;

public record CombatantView(
    String id,
    CombatSide side,
    int hp,
    int maxHp,
    int ac,
    int majorActions,
    int minorActions,
    int movementRemaining,
    boolean dying,
    int statusCount
) {}
