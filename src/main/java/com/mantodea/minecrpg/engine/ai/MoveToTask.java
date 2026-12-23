package com.mantodea.minecrpg.engine.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class MoveToTask implements NpcTask {
    private final Vec3 target;

    private final double speed;

    private final int timeoutTicks;

    private int elapsed;

    public MoveToTask(Vec3 target, double speed, int timeoutTicks) {
        this.target = target;
        this.speed = speed;
        this.timeoutTicks = Math.max(1, timeoutTicks);
    }

    @Override
    public boolean canStart(NpcMind mind) {
        return target != null;
    }

    @Override
    public void start(NpcMind mind, ServerLevel level) {
        elapsed = 0;
        mind.npc().getNavigation().moveTo(target.x, target.y, target.z, speed);
    }

    @Override
    public boolean tick(NpcMind mind, ServerLevel level) {
        elapsed++;

        if (mind.npc().distanceToSqr(target) <= 0.25)
            return true;

        return elapsed >= timeoutTicks || mind.npc().getNavigation().isDone();
    }

    @Override
    public void stop(NpcMind mind) {
        mind.npc().getNavigation().stop();
    }

    @Override
    public String debugName() {
        return "MoveToTask";
    }
}
