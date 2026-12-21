package com.mantodea.minecrpg.engine.derived;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public final class DerivedStatAccess {
    private static final Map<UUID, Map<ResourceLocation, Double>> CACHE = new HashMap<>();

    private static final ThreadLocal<Set<ResourceLocation>> EVALUATING = ThreadLocal.withInitial(HashSet::new);

    private DerivedStatAccess() {}

    public static double getValue(LivingEntity entity, ResourceLocation id) {
        if (entity == null || id == null)
            throw new IllegalArgumentException("entity and derived stat id are required");

        synchronized (CACHE) {
            var cache = CACHE.get(entity.getUUID());

            if (cache != null && cache.containsKey(id))
                return cache.get(id);
        }

        var stack = EVALUATING.get();

        if (!stack.add(id))
            throw new IllegalStateException("cyclic derived stat dependency: " + id);

        try {
            var definition = DerivedStatRegistry.require(id);
            var value = definition.formula().applyAsDouble(new DerivedStatContext(entity));

            if (Double.isNaN(value) || Double.isInfinite(value))
                throw new IllegalStateException("invalid derived stat value: " + id);

            synchronized (CACHE) {
                CACHE
                    .computeIfAbsent(entity.getUUID(), ignored -> new HashMap<>())
                    .put(id, value);
            }

            return value;
        } finally {
            stack.remove(id);

            if (stack.isEmpty())
                EVALUATING.remove();
        }
    }

    public static void invalidate(LivingEntity entity) {
        if (entity == null)
            return;

        synchronized (CACHE) {
            CACHE.remove(entity.getUUID());
        }
    }

    public static void invalidate(LivingEntity entity, ResourceLocation id) {
        if (entity == null || id == null)
            return;

        synchronized (CACHE) {
            var cache = CACHE.get(entity.getUUID());

            if (cache != null) {
                cache.remove(id);

                if (cache.isEmpty())
                    CACHE.remove(entity.getUUID());
            }
        }
    }

    public static void clearAll() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }
}
