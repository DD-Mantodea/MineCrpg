package com.mantodea.minecrpg.client.audio;

import com.mojang.blaze3d.audio.ListenerTransform;
import net.minecraft.world.phys.Vec3;

public final class AudioSpatializer {
    private static volatile ListenerTransform listenerTransform;

    private AudioSpatializer() {}

    public static void setListenerTransform(ListenerTransform transform) {
        listenerTransform = transform;
    }

    public static void clear() {
        listenerTransform = null;
    }

    public static Vec3 flattenPosition(Vec3 sourcePosition) {
        var transform = listenerTransform;

        if (transform == null)
            return sourcePosition;

        var listenerPosition = transform.position();

        var forward = transform.forward().normalize();

        if (forward.lengthSqr() < 1.0E-6)
            return sourcePosition;

        var distance = sourcePosition.distanceTo(listenerPosition);

        return listenerPosition.add(forward.scale(distance));
    }
}
