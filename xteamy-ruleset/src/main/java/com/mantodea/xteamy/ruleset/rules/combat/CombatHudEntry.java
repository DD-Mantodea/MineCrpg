package com.mantodea.xteamy.ruleset.rules.combat;

public final class CombatHudEntry {
    public String id = "";

    public String name = "";

    public String side = "";

    public int hp;

    public int maxHp;

    public boolean dying;

    public boolean current;

    public double movementRemaining;

    public int majorActions;

    public int minorActions;

    public CombatHudEntry() {}

    public CombatHudEntry(
        String id,
        String name,
        String side,
        int hp,
        int maxHp,
        boolean dying,
        boolean current
    ) {
        this.id = id;
        this.name = name;
        this.side = side;
        this.hp = hp;
        this.maxHp = maxHp;
        this.dying = dying;
        this.current = current;
    }

    public CombatHudEntry(
        String id,
        String name,
        String side,
        int hp,
        int maxHp,
        boolean dying,
        boolean current,
        int movementRemaining
    ) {
        this(id, name, side, hp, maxHp, dying, current);
        this.movementRemaining = movementRemaining;
    }

    public CombatHudEntry(
        String id,
        String name,
        String side,
        int hp,
        int maxHp,
        boolean dying,
        boolean current,
        int movementRemaining,
        int majorActions,
        int minorActions
    ) {
        this(id, name, side, hp, maxHp, dying, current, movementRemaining);
        this.majorActions = majorActions;
        this.minorActions = minorActions;
    }
}
