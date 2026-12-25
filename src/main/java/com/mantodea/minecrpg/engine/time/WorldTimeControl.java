package com.mantodea.minecrpg.engine.time;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class WorldTimeControl {
    private static volatile WorldTimePolicy policy;

    private WorldTimeControl() {}

    public static void register(WorldTimePolicy value) {
        if (value == null)
            throw new IllegalArgumentException("world time policy is required");
        if (policy != null)
            throw new IllegalStateException("world time policy is already registered");

        policy = value;
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var value = policy;

        if (value != null)
            value.onServerTick(event.getServer());
    }

    public static void clearAll() {
        var value = policy;

        if (value != null)
            value.clear();
    }
}
