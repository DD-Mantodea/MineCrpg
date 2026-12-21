package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public class ActionRegistry<T extends ActionDefinition> {
    protected final Map<ResourceLocation, T> actions = new HashMap<>();

    protected final Map<ResourceLocation, ActionHandler> handlers = new HashMap<>();

    public void register(T action) {
        if (action == null)
            throw new IllegalArgumentException("action cannot be null");

        if (actions.containsKey(action.id()))
            throw new IllegalArgumentException("duplicate action: " + action.id());

        actions.put(action.id(), action);
    }

    public void register(T action, ActionHandler handler) {
        if (handler == null)
            throw new IllegalArgumentException("action handler is required");

        register(action);

        handlers.put(action.id(), handler);
    }

    public Optional<T> get(ResourceLocation id) {
        return Optional.ofNullable(id == null ? null : actions.get(id));
    }

    public T getOrThrow(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("unknown action: " + id));
    }

    public Optional<ActionHandler> handler(ResourceLocation id) {
        var visited = new HashSet<ResourceLocation>();
        var current = id;

        while (current != null && visited.add(current)) {
            var handler = handlers.get(current);

            if (handler != null)
                return Optional.of(handler);

            var definition = actions.get(current);
            current = definition == null ? null : definition.parentId();
        }

        return Optional.empty();
    }

    public ActionResult execute(ResourceLocation id, ActionContext context) {
        var definition = get(id).orElse(null);
        var handler = handler(id).orElse(null);

        if (definition == null || handler == null)
            return ActionResult.failed("unknown action: " + id);

        return handler.execute(definition, context);
    }
}
