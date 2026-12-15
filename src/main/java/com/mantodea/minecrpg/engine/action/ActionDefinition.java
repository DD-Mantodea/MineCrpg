package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.Objects;

import net.minecraft.resources.ResourceLocation;

public final class ActionDefinition {
    private final ResourceLocation id;

    private final int majorCost;

    private final int minorCost;

    private final HashMap<ResourceLocation, Integer> resourceCosts = new HashMap<>();

    public ActionDefinition(
        ResourceLocation id,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");

        if (majorCost < 0 || minorCost < 0)
            throw new IllegalArgumentException("action costs cannot be negative");

        this.majorCost = majorCost;

        this.minorCost = minorCost;

        Objects.requireNonNull(resourceCosts, "resourceCosts cannot be null");

        for (var entry : resourceCosts.entrySet()) {
            var resource = Objects.requireNonNull(entry.getKey(), "resource id cannot be null");

            var amount = entry.getValue();

            if (amount == null || amount < 0)
                throw new IllegalArgumentException("resource cost cannot be negative");

            if (amount > 0)
                this.resourceCosts.put(resource, amount);
        }
    }

    public ResourceLocation id() {
        return id;
    }

    public int majorCost() {
        return majorCost;
    }

    public int minorCost() {
        return minorCost;
    }

    public HashMap<ResourceLocation, Integer> resourceCosts() {
        return new HashMap<>(resourceCosts);
    }
}
