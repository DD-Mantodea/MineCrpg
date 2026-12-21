package com.mantodea.minecrpg.engine.time;

import net.minecraft.server.MinecraftServer;

public interface WorldTimePolicy {
    void onServerTick(MinecraftServer server);

    default void clear() {}
}
