package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class ActionRegistry {
    private final HashMap<ResourceLocation, ActionDefinition> actions = new HashMap<>();

    private final HashMap<ResourceLocation, ActionHandler> handlers = new HashMap<>();

    public void register(ActionDefinition action) {
        Objects.requireNonNull(action, "action cannot be null");

        if (actions.containsKey(action.id()))
            throw new IllegalArgumentException("Duplicate action id: " + action.id());

        actions.put(action.id(), action);
    }

    public void register(ActionDefinition action, ActionHandler handler) {
        register(action);

        if (handler == null)
            throw new IllegalArgumentException("Action handler cannot be null");

        handlers.put(action.id(), handler);
    }

    public Optional<ActionHandler> handler(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        return Optional.ofNullable(handlers.get(id));
    }

    public Optional<ActionDefinition> get(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        return Optional.ofNullable(actions.get(id));
    }

    public ActionDefinition getOrThrow(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("Unknown action id: " + id));
    }

    public boolean contains(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        return actions.containsKey(id);
    }

    public int size() {
        return actions.size();
    }
}
