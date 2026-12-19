package com.mantodea.minecrpg.engine.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;
import java.util.List;

public final class ActionRegistry {
    private final HashMap<ResourceLocation, ActionDefinition> actions = new HashMap<>();

    private final HashMap<ResourceLocation, ActionHandler> handlers = new HashMap<>();

    private final HashMap<ResourceLocation, ResolvedAction> resolvedCache = new HashMap<>();

    public void register(ActionDefinition action) {
        Objects.requireNonNull(action, "action cannot be null");

        if (actions.containsKey(action.id()))
            throw new IllegalArgumentException("Duplicate action id: " + action.id());

        actions.put(action.id(), action);
        resolvedCache.clear();
    }

    public void register(ActionDefinition action, ActionHandler handler) {
        register(action);

        if (handler == null)
            throw new IllegalArgumentException("Action handler cannot be null");

        handlers.put(action.id(), handler);
    }

    public Optional<ActionHandler> handler(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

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

    /**
     * Resolve presentation and range defaults through the parent chain.
     * Costs remain explicit on the concrete action.
     */
    public ResolvedAction resolve(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        var cached = resolvedCache.get(id);

        if (cached != null)
            return cached;

        var chain = new ArrayList<ActionDefinition>();
        var visited = new HashSet<ResourceLocation>();
        var current = actions.get(id);

        if (current == null)
            throw new IllegalArgumentException("Unknown action id: " + id);

        while (current != null) {
            if (!visited.add(current.id()))
                throw new IllegalStateException("Action inheritance cycle at: " + current.id());

            chain.add(current);
            current = current.parentId() == null ? null : actions.get(current.parentId());

            if (current == null && chain.get(chain.size() - 1).parentId() != null)
                throw new IllegalArgumentException("Missing action parent for: " + id);
        }

        String kind = null;
        String icon = null;
        ResourceLocation animation = null;
        var range = Double.NaN;
        List<DamageComponent> damage = null;
        Integer hitTick = null;

        for (var index = chain.size() - 1; index >= 0; index--) {
            var definition = chain.get(index);

            if (definition.kind() != null)
                kind = definition.kind();

            if (definition.icon() != null)
                icon = definition.icon();

            if (definition.animation() != null)
                animation = definition.animation();

            if (!Double.isNaN(definition.range()))
                range = definition.range();

            if (definition.damage() != null)
                damage = definition.damage();

            if (definition.hitTick() != null)
                hitTick = definition.hitTick();
        }

        var leaf = chain.get(0);
        var resolved = new ResolvedAction(
            leaf.id(),
            kind,
            icon,
            animation,
            Double.isNaN(range) ? 0.0 : range,
            damage == null
                ? List.of(new DamageComponent(1, "physical", "base"))
                : damage,
            leaf.majorCost(),
            leaf.minorCost(),
            leaf.resourceCosts(),
            hitTick == null ? 0 : Math.max(0, hitTick)
        );

        if (resolved.majorCost() < 0 || resolved.minorCost() < 0)
            throw new IllegalArgumentException("Invalid action costs for: " + id);

        resolvedCache.put(id, resolved);
        return resolved;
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
