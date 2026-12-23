package com.mantodea.minecrpg.engine.ai;

import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.server.level.ServerLevel;

public final class NpcAiScheduler {
    private NpcAiScheduler() {}

    public static void tick(ServerLevel level, NpcEntity npc) {
        if (!npc.isAlive())
            return;

        var mind = npc.getAiMind();

        if (mind.profile() == null)
            return;

        var nearbyPlayer = level.getNearestPlayer(npc, 48.0);
        var interval = nearbyPlayer == null ? 20 : 2;

        if ((npc.tickCount + npc.getId()) % interval != 0)
            return;

        mind.tick(level);
    }
}
