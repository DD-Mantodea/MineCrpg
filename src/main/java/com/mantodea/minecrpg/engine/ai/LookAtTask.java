package com.mantodea.minecrpg.engine.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class LookAtTask implements NpcTask {
    private final Entity target;

    private final int durationTicks;

    private int remaining;

    public LookAtTask(Entity target, int durationTicks) {
        this.target = target;
        this.durationTicks = Math.max(1, durationTicks);
    }

    @Override
    public boolean canStart(NpcMind mind) {
        return target != null && target.isAlive();
    }

    @Override
    public void start(NpcMind mind, ServerLevel level) {
        remaining = durationTicks;
    }

    @Override
    public boolean tick(NpcMind mind, ServerLevel level) {
        if (target == null || !target.isAlive())
            return true;

        mind.npc().getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (remaining > 0)
            remaining--;

        return remaining <= 0;
    }

    @Override
    public String debugName() {
        return "LookAtTask";
    }
}
