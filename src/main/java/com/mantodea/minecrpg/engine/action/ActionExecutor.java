package com.mantodea.minecrpg.engine.action;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

import com.mantodea.minecrpg.engine.runtime.ActionCounts;

import net.minecraft.resources.ResourceLocation;

public final class ActionExecutor {
    private ActionExecutor() {}

    public static boolean canExecute(
        ActionCost cost,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources
    ) {
        Objects.requireNonNull(cost, "cost cannot be null");

        Objects.requireNonNull(actionCounts, "actionCounts cannot be null");

        Objects.requireNonNull(resources, "resources cannot be null");

        if (!actionCounts.canSpend(cost.majorActions(), cost.minorActions()))
            return false;

        for (var entry : cost.resourceCosts().entrySet()) {
            var resource = resources.get(entry.getKey());

            if (resource == null || !resource.canSpend(entry.getValue()))
                return false;
        }

        return true;
    }

    public static boolean execute(
        ActionCost cost,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources
    ) {
        if (!canExecute(cost, actionCounts, resources))
            return false;

        if (!actionCounts.spend(cost.majorActions(), cost.minorActions()))
            return false;

        var spent = new ArrayList<Map.Entry<ResourceLocation, Integer>>();

        try {
            for (var entry : cost.resourceCosts().entrySet()) {
                var resource = resources.get(entry.getKey());

                if (resource == null || !resource.spend(entry.getValue())) {
                    refundResources(resources, spent);
                    actionCounts.add(cost.majorActions(), cost.minorActions());
                    return false;
                }

                spent.add(Map.entry(entry.getKey(), entry.getValue()));
            }
        } catch (RuntimeException | Error exception) {
            refundResources(resources, spent);
            actionCounts.add(cost.majorActions(), cost.minorActions());
            throw exception;
        }

        return true;
    }

    public static void refund(
        ActionCost cost,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources
    ) {
        Objects.requireNonNull(cost, "cost cannot be null");

        Objects.requireNonNull(actionCounts, "actionCounts cannot be null");

        Objects.requireNonNull(resources, "resources cannot be null");

        actionCounts.add(cost.majorActions(), cost.minorActions());

        for (var entry : cost.resourceCosts().entrySet()) {
            var resource = resources.get(entry.getKey());

            if (resource != null)
                resource.restore(entry.getValue());
        }
    }

    private static void refundResources(
        Map<ResourceLocation, ? extends ActionResource> resources,
        ArrayList<Map.Entry<ResourceLocation, Integer>> spent
    ) {
        for (var entry : spent) {
            var resource = resources.get(entry.getKey());

            if (resource != null)
                resource.restore(entry.getValue());
        }
    }
}
