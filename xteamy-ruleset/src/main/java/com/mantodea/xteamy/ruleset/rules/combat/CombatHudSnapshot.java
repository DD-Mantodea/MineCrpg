package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;

public final class CombatHudSnapshot {
    public String sessionId = "";

    public int round;

    public boolean active;

    public boolean turnModeActive;

    public int turnCooldownTicks;

    public int turnCooldownTotalTicks;

    public ArrayList<CombatHudEntry> order = new ArrayList<>();

    public CombatHudSnapshot() {}

    public CombatHudSnapshot(String sessionId, int round, boolean active, ArrayList<CombatHudEntry> order) {
        this.sessionId = sessionId;
        this.round = round;
        this.active = active;
        this.order = order;
    }

    public static CombatHudSnapshot inactive() {
        return new CombatHudSnapshot("", 0, false, new ArrayList<>());
    }
}
