package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;

import com.mantodea.minecrpg.engine.runtime.ActionCounts;
import com.mantodea.minecrpg.engine.runtime.ResourcePool;

import net.minecraft.resources.ResourceLocation;

/**
 * Minimal action lifecycle: validate/spend action resources, execute the
 * handler, and return a result for later presentation layers.
 */
public final class ActionRuntime {
    private ActionRuntime() {}

    public static ActionResult execute(
        ActionRegistry registry,
        ResourceLocation actionId,
        ActionCounts actionCounts,
        HashMap<ResourceLocation, ResourcePool> resources,
        ActionContext context
    ) {
        if (registry == null || actionId == null)
            return ActionResult.failed("Action is not configured");

        var action = registry.get(actionId).orElse(null);
        var handler = registry.handler(actionId).orElse(null);

        if (action == null || handler == null)
            return ActionResult.failed("Unknown action: " + actionId);

        return execute(action, actionCounts, resources, handler, context);
    }

    public static ActionResult execute(
        ActionDefinition action,
        ActionCounts actionCounts,
        HashMap<ResourceLocation, ResourcePool> resources,
        ActionHandler handler,
        ActionContext context
    ) {
        if (action == null || handler == null)
            return ActionResult.failed("Action is not configured");

        if (!ActionExecutor.canExecute(action, actionCounts, resources))
            return ActionResult.failed("Insufficient action resources");

        var result = handler.execute(action, context);

        if (result == null)
            return ActionResult.failed("Action handler returned no result");

        if (result.success())
            ActionExecutor.execute(action, actionCounts, resources);

        return result;
    }
}
