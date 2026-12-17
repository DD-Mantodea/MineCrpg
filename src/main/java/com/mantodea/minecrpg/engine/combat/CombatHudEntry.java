package com.mantodea.minecrpg.engine.combat;

public final class CombatHudEntry {
    public String id = "";

    public String name = "";

    public String side = "";

    public int hp;

    public int maxHp;

    public boolean dying;

    public boolean current;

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
}
