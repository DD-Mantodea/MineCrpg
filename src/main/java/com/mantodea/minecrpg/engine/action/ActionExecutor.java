package com.mantodea.minecrpg.engine.action;

import java.util.Map;
import java.util.Objects;

import com.mantodea.minecrpg.engine.runtime.ActionCounts;
import com.mantodea.minecrpg.engine.runtime.ResourcePool;

import net.minecraft.resources.ResourceLocation;

public final class ActionExecutor {
    private ActionExecutor() {}

    public static boolean canExecute(
        ActionCost cost,
        ActionCounts actionCounts,
        Map<ResourceLocation, ResourcePool> resources
    ) {
        Objects.requireNonNull(cost, "cost cannot be null");

        Objects.requireNonNull(actionCounts, "actionCounts cannot be null");

        Objects.requireNonNull(resources, "resources cannot be null");

        if (!actionCounts.canSpend(cost.majorActions(), cost.minorActions()))
            return false;

        for (var entry : cost.resourceCosts().entrySet()) {
            var pool = resources.get(entry.getKey());

            if (pool == null || !pool.canSpend(entry.getValue()))
                return false;
        }

        return true;
    }

    public static boolean execute(
        ActionCost cost,
        ActionCounts actionCounts,
        Map<ResourceLocation, ResourcePool> resources
    ) {
        if (!canExecute(cost, actionCounts, resources))
            return false;

        actionCounts.spend(cost.majorActions(), cost.minorActions());

        for (var entry : cost.resourceCosts().entrySet())
            resources.get(entry.getKey()).spend(entry.getValue());

        return true;
    }
}
