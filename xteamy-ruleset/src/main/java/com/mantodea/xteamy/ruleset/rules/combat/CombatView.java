package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;

public record CombatView(
    String sessionId,
    int round,
    boolean active,
    ArrayList<String> currentGroup,
    ArrayList<CombatantView> order
) {}
