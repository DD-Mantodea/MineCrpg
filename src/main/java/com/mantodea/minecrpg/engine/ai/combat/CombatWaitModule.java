package com.mantodea.minecrpg.engine.ai.combat;

public final class CombatWaitModule implements NpcCombatModule {
    private final int durationTicks;

    private int remaining;

    public CombatWaitModule(int durationTicks) {
        this.durationTicks = Math.max(1, durationTicks);
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public boolean canStart(NpcCombatContext context) {
        return true;
    }

    @Override
    public void start(NpcCombatContext context) {
        remaining = durationTicks;
    }

    @Override
    public boolean tick(NpcCombatContext context) {
        if (remaining > 0)
            remaining--;

        return remaining <= 0;
    }

    @Override
    public String debugName() {
        return "CombatWaitModule(" + durationTicks + ")";
    }
}
