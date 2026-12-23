package com.mantodea.minecrpg.engine.ai.combat;

public interface NpcCombatModule {
    int priority();

    boolean canStart(NpcCombatContext context);

    void start(NpcCombatContext context);

    boolean tick(NpcCombatContext context);

    default boolean canContinue(NpcCombatContext context) {
        return true;
    }

    default boolean failed(NpcCombatContext context) {
        return false;
    }

    default void stop(NpcCombatContext context) {
    }

    default String debugName() {
        return getClass().getSimpleName();
    }
}
