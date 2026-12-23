package com.mantodea.minecrpg.client.audio;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class AudioDistanceProbe {
    private static volatile Vec3 listenerPosition;

    private static volatile Vec3 probePosition;

    private AudioDistanceProbe() {}

    public static boolean update(Camera camera, Player player) {
        if (camera == null || !camera.isInitialized() || player == null)
            return false;

        var nextListener = camera.getPosition();

        var nextProbe = player.getEyePosition();

        var previousListener = listenerPosition;

        var previousProbe = probePosition;

        listenerPosition = nextListener;

        probePosition = nextProbe;

        if (previousListener == null || previousProbe == null)
            return true;

        return previousListener.distanceToSqr(nextListener) > 1.0E-6
            || previousProbe.distanceToSqr(nextProbe) > 1.0E-6;
    }

    public static Vec3 transform(Vec3 source) {
        var listener = listenerPosition;

        var probe = probePosition;

        if (listener == null || probe == null)
            return source;

        var listenerX = source.x - listener.x;

        var listenerY = source.y - listener.y;

        var listenerZ = source.z - listener.z;

        var listenerDistance = Math.sqrt(
            listenerX * listenerX + listenerY * listenerY + listenerZ * listenerZ
        );

        if (listenerDistance < 1.0E-5)
            return source;

        var probeX = source.x - probe.x;

        var probeY = source.y - probe.y;

        var probeZ = source.z - probe.z;

        var probeDistance = Math.sqrt(probeX * probeX + probeY * probeY + probeZ * probeZ);

        var scale = probeDistance / listenerDistance;

        return new Vec3(
            listener.x + listenerX * scale,
            listener.y + listenerY * scale,
            listener.z + listenerZ * scale
        );
    }
}
