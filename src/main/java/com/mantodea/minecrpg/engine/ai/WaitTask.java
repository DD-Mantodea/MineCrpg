package com.mantodea.minecrpg.engine.ai;

import net.minecraft.server.level.ServerLevel;

public final class WaitTask implements NpcTask {
    private final int durationTicks;

    private int remaining;

    public WaitTask(int durationTicks) {
        this.durationTicks = Math.max(1, durationTicks);
    }

    @Override
    public boolean canStart(NpcMind mind) {
        return true;
    }

    @Override
    public void start(NpcMind mind, ServerLevel level) {
        remaining = durationTicks;
    }

    @Override
    public boolean tick(NpcMind mind, ServerLevel level) {
        if (remaining > 0)
            remaining--;

        return remaining <= 0;
    }

    @Override
    public String debugName() {
        return "WaitTask(" + durationTicks + ")";
    }
}
