package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.Map;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.action.ActionCost;
import com.mantodea.minecrpg.engine.action.ActionExecutor;
import com.mantodea.minecrpg.engine.action.ActionHandler;
import com.mantodea.minecrpg.engine.action.ActionResource;
import com.mantodea.minecrpg.engine.runtime.ActionCounts;

import net.minecraft.resources.ResourceLocation;

public final class ActionRuntime {
    private ActionRuntime() {}

    public static XTeamYActionResult execute(
        XTeamYActionRegistry registry,
        ResourceLocation actionId,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources,
        ActionContext context
    ) {
        if (registry == null || actionId == null)
            return XTeamYActionResult.failed("Action is not configured");

        var action = registry.get(actionId).orElse(null);
        var handler = registry.handler(actionId).orElse(null);

        if (action == null || handler == null)
            return XTeamYActionResult.failed("Unknown action: " + actionId);

        return execute(action, action.cost(), actionCounts, resources, handler, context);
    }

    public static XTeamYActionResult execute(
        XTeamYActionDefinition action,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources,
        ActionHandler handler,
        ActionContext context
    ) {
        return execute(
            action,
            new ActionCost(majorCost, minorCost, resourceCosts),
            actionCounts,
            resources,
            handler,
            context
        );
    }

    public static XTeamYActionResult execute(
        XTeamYActionDefinition action,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources,
        ActionHandler handler,
        ActionContext context
    ) {
        if (action == null)
            return XTeamYActionResult.failed("Action is not configured");

        return execute(action, action.cost(), actionCounts, resources, handler, context);
    }

    private static XTeamYActionResult execute(
        XTeamYActionDefinition action,
        ActionCost cost,
        ActionCounts actionCounts,
        Map<ResourceLocation, ? extends ActionResource> resources,
        ActionHandler handler,
        ActionContext context
    ) {
        if (action == null || handler == null)
            return XTeamYActionResult.failed("Action is not configured");

        if (!ActionExecutor.execute(cost, actionCounts, resources))
            return XTeamYActionResult.failed("Insufficient action resources");

        try {
            var raw = handler.execute(action, context);

            if (!(raw instanceof XTeamYActionResult result)) {
                ActionExecutor.refund(cost, actionCounts, resources);

                return XTeamYActionResult.failed("Action handler returned no result");
            }

            if (!result.success())
                ActionExecutor.refund(cost, actionCounts, resources);

            return result;
        } catch (RuntimeException | Error exception) {
            ActionExecutor.refund(cost, actionCounts, resources);

            throw exception;
        }
    }
}
