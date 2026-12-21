package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.Objects;

import com.mantodea.minecrpg.engine.runtime.ActionCounts;
import com.mantodea.minecrpg.engine.runtime.ResourcePool;

import net.minecraft.resources.ResourceLocation;

public final class ActionExecutor {
    private ActionExecutor() {}

    public static boolean canExecute(
        ActionDefinition action,
        ActionCounts actionCounts,
        HashMap<ResourceLocation, ResourcePool> resources
    ) {
        Objects.requireNonNull(action, "action cannot be null");

        Objects.requireNonNull(actionCounts, "actionCounts cannot be null");

        Objects.requireNonNull(resources, "resources cannot be null");

        if (!actionCounts.canSpend(action.majorCost(), action.minorCost()))
            return false;

        for (var entry : action.resourceCosts().entrySet()) {
            var pool = resources.get(entry.getKey());

            if (pool == null || !pool.canSpend(entry.getValue()))
                return false;
        }

        return true;
    }

    public static boolean execute(
        ActionDefinition action,
        ActionCounts actionCounts,
        HashMap<ResourceLocation, ResourcePool> resources
    ) {
        if (!canExecute(action, actionCounts, resources))
            return false;

        actionCounts.spend(action.majorCost(), action.minorCost());

        for (var entry : action.resourceCosts().entrySet())
            resources.get(entry.getKey()).spend(entry.getValue());

        return true;
    }
}
