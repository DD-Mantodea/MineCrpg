package com.mantodea.xteamy.ruleset.rules.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import com.mantodea.minecrpg.engine.action.ActionHandler;
import com.mantodea.minecrpg.engine.action.ActionRegistry;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;

public final class XTeamYActionRegistry extends ActionRegistry<XTeamYActionDefinition> {
    private final HashMap<ResourceLocation, ResolvedAction> resolvedCache = new HashMap<>();

    @Override
    public void register(XTeamYActionDefinition action) {
        super.register(action);
        resolvedCache.clear();
    }

    @Override
    public void register(XTeamYActionDefinition action, ActionHandler handler) {
        super.register(action, handler);
        resolvedCache.clear();
    }

    public ResolvedAction resolve(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        var cached = resolvedCache.get(id);

        if (cached != null)
            return cached;

        var chain = new ArrayList<XTeamYActionDefinition>();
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
        ActionTargeting targeting = null;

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

            if (definition.targeting() != null)
                targeting = definition.targeting();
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
            hitTick == null ? 0 : Math.max(0, hitTick),
            targeting == null ? ActionTargeting.singleMelee() : targeting
        );

        if (resolved.majorCost() < 0 || resolved.minorCost() < 0)
            throw new IllegalArgumentException("Invalid action costs for: " + id);

        resolvedCache.put(id, resolved);
        return resolved;
    }

    public boolean contains(ResourceLocation id) {
        return id != null && actions.containsKey(id);
    }

    public List<ResourceLocation> actionIds() {
        return List.copyOf(actions.keySet());
    }

    public int size() {
        return actions.size();
    }
}
