package com.mantodea.xteamy.ruleset.rules.combat;

import com.mantodea.xteamy.ruleset.rules.combat.CombatSide;

public record CombatantView(
    String id,
    CombatSide side,
    int hp,
    int maxHp,
    int ac,
    int majorActions,
    int minorActions,
    boolean dying,
    int statusCount
) {}
