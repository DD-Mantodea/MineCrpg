package com.mantodea.minecrpg.engine.action;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;

public final class ActionCost {
    public static final ActionCost FREE = new ActionCost(0, 0, Map.of());

    private final int majorActions;

    private final int minorActions;

    private final Map<ResourceLocation, Integer> resourceCosts;

    public ActionCost(int majorActions, int minorActions, Map<ResourceLocation, Integer> resourceCosts) {
        if (majorActions < 0 || minorActions < 0)
            throw new IllegalArgumentException("action counts cannot be negative");

        if (resourceCosts == null)
            throw new IllegalArgumentException("resourceCosts cannot be null");

        var costs = new HashMap<ResourceLocation, Integer>();

        for (var entry : resourceCosts.entrySet()) {
            if (entry.getKey() == null)
                throw new IllegalArgumentException("resource id cannot be null");

            if (entry.getValue() == null || entry.getValue() < 0)
                throw new IllegalArgumentException("resource cost cannot be negative");

            if (entry.getValue() > 0)
                costs.put(entry.getKey(), entry.getValue());
        }

        this.majorActions = majorActions;

        this.minorActions = minorActions;

        this.resourceCosts = Collections.unmodifiableMap(costs);
    }

    public int majorActions() {
        return majorActions;
    }

    public int minorActions() {
        return minorActions;
    }

    public Map<ResourceLocation, Integer> resourceCosts() {
        return resourceCosts;
    }
}
