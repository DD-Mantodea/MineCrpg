package com.mantodea.minecrpg.engine.action;

import net.minecraft.util.RandomSource;

/**
 * Minimal execution context for a gameplay action. Follow-up action types can
 * add their own target/projectile data without changing the dispatcher.
 */
public interface ActionContext {
    String actorId();

    String targetId();

    double distance();

    RandomSource random();
}
