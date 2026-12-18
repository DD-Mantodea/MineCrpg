package com.mantodea.minecrpg.animation;

/**
 * Server-side data needed by an animation backend. Keep this small and
 * gameplay-oriented; rendering-specific values belong to the client layer.
 */
public record AnimationContext(int entityId, int amount) {
    public static AnimationContext empty() {
        return new AnimationContext(-1, 0);
    }
}
