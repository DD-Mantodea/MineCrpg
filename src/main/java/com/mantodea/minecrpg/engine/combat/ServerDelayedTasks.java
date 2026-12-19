package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import com.mantodea.minecrpg.MineCrpg;

/**
 * Server-tick scheduler for delayed combat impacts. Minecraft's TickTask
 * first argument is not a delay when used through MinecraftServer#tell, so
 * combat timing is kept here and evaluated against the real server tick.
 */
public final class ServerDelayedTasks {
    private static final ArrayList<Entry> ENTRIES = new ArrayList<>();

    private ServerDelayedTasks() {}

    private record Entry(MinecraftServer server, int dueTick, Runnable task) {}

    public static void schedule(MinecraftServer server, int delayTicks, Runnable task) {
        if (server == null || task == null)
            return;

        var delay = Math.max(0, delayTicks);

        if (delay == 0) {
            task.run();
            return;
        }

        ENTRIES.add(new Entry(server, server.getTickCount() + delay, task));
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        var now = server.getTickCount();
        var due = new ArrayList<Entry>();

        ENTRIES.removeIf(entry -> {
            if (entry.server() == server && entry.dueTick() <= now) {
                due.add(entry);
                return true;
            }

            return false;
        });

        for (var entry : due) {
            try {
                entry.task().run();
            } catch (RuntimeException exception) {
                MineCrpg.LOGGER.warn("[MineCrpg-AttackDebug] delayed task failed", exception);
            }
        }
    }
}
