package com.mantodea.xteamy.ruleset.rules.action;

import net.minecraft.util.RandomSource;





public interface ActionContext {
    String actorId();

    String targetId();

    double distance();

    RandomSource random();
}
