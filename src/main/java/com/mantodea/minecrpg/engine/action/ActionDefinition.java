package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import net.minecraft.resources.ResourceLocation;

public final class ActionDefinition {
    private final ResourceLocation id;

    private final int majorCost;

    private final int minorCost;

    private final HashMap<ResourceLocation, Integer> resourceCosts = new HashMap<>();

    private final ResourceLocation parentId;

    private final String icon;

    private final ResourceLocation animation;

    private final double range;

    private final String kind;

    private final List<DamageComponent> damage;

    /** Server ticks after animation start before damage is resolved; null inherits. */
    private final Integer hitTick;

    public ActionDefinition(
        ResourceLocation id,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts
    ) {
        this(id, majorCost, minorCost, resourceCosts, null, null, null, Double.NaN, null, null);
    }

    public ActionDefinition(
        ResourceLocation id,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts,
        ResourceLocation parentId,
        String icon,
        ResourceLocation animation,
        double range,
        String kind
    ) {
        this(id, majorCost, minorCost, resourceCosts, parentId, icon, animation, range, kind, null);
    }

    public ActionDefinition(
        ResourceLocation id,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts,
        ResourceLocation parentId,
        String icon,
        ResourceLocation animation,
        double range,
        String kind,
        List<DamageComponent> damage
    ) {
        this(id, majorCost, minorCost, resourceCosts, parentId, icon, animation, range, kind, damage, null);
    }

    public ActionDefinition(
        ResourceLocation id,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts,
        ResourceLocation parentId,
        String icon,
        ResourceLocation animation,
        double range,
        String kind,
        List<DamageComponent> damage,
        Integer hitTick
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");

        if (majorCost < 0 || minorCost < 0)
            throw new IllegalArgumentException("action costs cannot be negative");

        this.majorCost = majorCost;

        this.minorCost = minorCost;

        this.parentId = parentId;

        this.icon = icon;

        this.animation = animation;

        this.range = range;

        this.kind = kind;

        this.damage = damage == null ? null : List.copyOf(damage);

        this.hitTick = hitTick;

        Objects.requireNonNull(resourceCosts, "resourceCosts cannot be null");

        for (var entry : resourceCosts.entrySet()) {
            var resource = Objects.requireNonNull(entry.getKey(), "resource id cannot be null");

            var amount = entry.getValue();

            if (amount == null || amount < 0)
                throw new IllegalArgumentException("resource cost cannot be negative");

            if (amount > 0)
                this.resourceCosts.put(resource, amount);
        }
    }

    public ResourceLocation id() {
        return id;
    }

    public int majorCost() {
        return majorCost;
    }

    public int minorCost() {
        return minorCost;
    }

    public HashMap<ResourceLocation, Integer> resourceCosts() {
        return new HashMap<>(resourceCosts);
    }

    public ResourceLocation parentId() {
        return parentId;
    }

    public String icon() {
        return icon;
    }

    public ResourceLocation animation() {
        return animation;
    }

    public double range() {
        return range;
    }

    public String kind() {
        return kind;
    }

    public List<DamageComponent> damage() {
        return damage;
    }

    public Integer hitTick() {
        return hitTick;
    }
}
