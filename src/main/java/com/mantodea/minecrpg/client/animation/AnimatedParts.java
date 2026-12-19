package com.mantodea.minecrpg.client.animation;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.entity.LivingEntity;

public final class AnimatedParts {
    private static final Map<LivingEntity, Set<PlayerBodyPart>> CACHE = new HashMap<>();

    private static long cacheTick = Long.MIN_VALUE;

    private AnimatedParts() {}

    public static void clearCache() {
        CACHE.clear();
        cacheTick = Long.MIN_VALUE;
    }

    public static boolean isActive(LivingEntity entity) {
        return PlayerAnimatorParts.isActive(entity);
    }

    public static Set<PlayerBodyPart> get(LivingEntity entity) {
        var currentTick = entity.level().getGameTime();

        if (currentTick != cacheTick) {
            CACHE.clear();
            cacheTick = currentTick;
        }

        var parts = CACHE.get(entity);

        if (parts == null) {
            var collected = EnumSet.noneOf(PlayerBodyPart.class);
            PlayerAnimatorParts.collect(entity, collected);
            parts = collected.isEmpty() ? Collections.emptySet() : collected;
            CACHE.put(entity, parts);
        }

        return parts;
    }
}
