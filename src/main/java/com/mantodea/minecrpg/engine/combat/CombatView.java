package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;

public record CombatView(
    String sessionId,
    int round,
    boolean active,
    ArrayList<String> currentGroup,
    ArrayList<CombatantView> order
) {}
