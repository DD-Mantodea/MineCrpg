package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class ActionRegistry {
    private final Map<ResourceLocation, ActionHandler> handlers = new HashMap<>();

    public void register(ResourceLocation id, ActionHandler handler) {
        if (id == null || handler == null)
            throw new IllegalArgumentException("action id and handler are required");

        if (handlers.containsKey(id))
            throw new IllegalArgumentException("duplicate action handler: " + id);

        handlers.put(id, handler);
    }

    public Optional<ActionHandler> handler(ResourceLocation id) {
        return Optional.ofNullable(id == null ? null : handlers.get(id));
    }

    public ActionResult execute(ResourceLocation id, ActionContext context) {
        var handler = handler(id).orElse(null);

        if (handler == null)
            return ActionResult.failed("unknown action: " + id);

        return handler.execute(id, context);
    }
}
