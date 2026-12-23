package com.mantodea.minecrpg.engine.ai;

import net.minecraft.server.level.ServerLevel;

public interface NpcBehavior {
    boolean canStart(NpcMind mind);

    void start(NpcMind mind, ServerLevel level);

    boolean tick(NpcMind mind, ServerLevel level);

    default boolean canContinue(NpcMind mind) {
        return true;
    }

    default boolean failed(NpcMind mind) {
        return false;
    }

    default void stop(NpcMind mind) {
    }

    default String debugName() {
        return getClass().getSimpleName();
    }
}
