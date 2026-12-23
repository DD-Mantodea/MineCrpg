package com.mantodea.minecrpg.engine.ai.combat;

import java.util.Map;

import net.minecraft.resources.ResourceLocation;

public final class CombatAiArchetype {
    public static final String DAMAGE = "DAMAGE";
    public static final String DISTANCE = "DISTANCE";
    public static final String RANGE_BONUS = "RANGE_BONUS";
    public static final String FOCUS_LOW_HEALTH = "FOCUS_LOW_HEALTH";

    public static final CombatAiArchetype DEFAULT = new CombatAiArchetype(
        ResourceLocation.fromNamespaceAndPath("minecrpg", "default"),
        Map.of(DAMAGE, 1.0, DISTANCE, 0.15, RANGE_BONUS, 0.25, FOCUS_LOW_HEALTH, 0.5)
    );

    private final ResourceLocation id;

    private final Map<String, Double> weights;

    public CombatAiArchetype(ResourceLocation id, Map<String, Double> weights) {
        if (id == null || weights == null)
            throw new IllegalArgumentException("archetype id and weights are required");

        this.id = id;
        this.weights = Map.copyOf(weights);
    }

    public ResourceLocation id() {
        return id;
    }

    public double weight(String key, double fallback) {
        return weights.getOrDefault(key, fallback);
    }
}
