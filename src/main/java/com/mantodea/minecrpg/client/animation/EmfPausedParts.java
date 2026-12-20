package com.mantodea.minecrpg.client.animation;

import net.minecraft.client.model.geom.ModelPart;





public final class EmfPausedParts {
    private static Object[] pausedParts = new Object[0];

    private EmfPausedParts() {}

    public static void begin(ModelPart[] parts) {
        pausedParts = parts == null ? new Object[0] : parts;
    }

    public static boolean isPaused(Object part) {
        for (var paused : pausedParts) {
            if (paused == part)
                return true;
        }

        return false;
    }

    public static void clear() {
        pausedParts = new Object[0];
    }
}
