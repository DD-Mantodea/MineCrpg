package com.mantodea.minecrpg.client.animation;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;

/**
 * Client-side active NPC animation handles. The NPC renderer reads these
 * handles; the original Player Animator keyframes remain the source of truth.
 */
public final class NpcAnimationClient {
    private static final Map<Integer, KeyframeAnimationPlayer> ACTIVE = new ConcurrentHashMap<>();

    private static final Set<Integer> VANILLA_SWINGS = ConcurrentHashMap.newKeySet();

    private NpcAnimationClient() {}

    public static void cueVanillaSwing(int entityId) {
        VANILLA_SWINGS.add(entityId);
    }

    public static boolean consumeVanillaSwing(int entityId) {
        return VANILLA_SWINGS.remove(entityId);
    }

    public static void play(int entityId, KeyframeAnimationPlayer animation) {
        if (entityId < 0 || animation == null)
            return;

        ACTIVE.put(entityId, animation);
    }

    public static KeyframeAnimationPlayer get(int entityId) {
        return ACTIVE.get(entityId);
    }

    public static void stop(int entityId) {
        ACTIVE.remove(entityId);
    }

    public static void tick() {
        ACTIVE.entrySet().removeIf(entry -> {
            var animation = entry.getValue();
            animation.tick();
            return !animation.isActive();
        });
    }

    public static void clear() {
        ACTIVE.clear();
        VANILLA_SWINGS.clear();
    }
}
