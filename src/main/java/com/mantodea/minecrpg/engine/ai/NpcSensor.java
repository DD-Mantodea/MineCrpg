package com.mantodea.minecrpg.engine.ai;

import net.minecraft.server.level.ServerLevel;

public interface NpcSensor {
    int intervalTicks();

    void sense(ServerLevel level, NpcMind mind);
}
