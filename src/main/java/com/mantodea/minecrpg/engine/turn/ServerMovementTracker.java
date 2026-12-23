package com.mantodea.minecrpg.engine.turn;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class ServerMovementTracker {
    private static final long SAMPLE_TIMEOUT_NANOS = 2_000_000_000L;

    private static final double MAX_SINGLE_SAMPLE_DISTANCE = 8.0;

    private static final ConcurrentHashMap<UUID, Sample> SAMPLES = new ConcurrentHashMap<>();

    private record Sample(Vec3 position, long nanos) {}

    private ServerMovementTracker() {}

    public static double consumeDistance(ServerPlayer player) {
        if (player == null)
            return 0.0;

        var position = player.position();

        var now = System.nanoTime();

        var previous = SAMPLES.put(player.getUUID(), new Sample(position, now));

        if (previous == null || now - previous.nanos() > SAMPLE_TIMEOUT_NANOS)
            return 0.0;

        var distance = position.distanceTo(previous.position());

        if (!Double.isFinite(distance) || distance > MAX_SINGLE_SAMPLE_DISTANCE)
            return 0.0;

        return distance;
    }

    public static void clear(UUID playerId) {
        if (playerId != null)
            SAMPLES.remove(playerId);
    }

    public static void clearAll() {
        SAMPLES.clear();
    }
}
