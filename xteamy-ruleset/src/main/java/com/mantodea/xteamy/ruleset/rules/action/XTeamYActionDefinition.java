package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import com.mantodea.minecrpg.engine.action.ActionCost;
import com.mantodea.minecrpg.engine.action.ActionDefinition;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;

public final class XTeamYActionDefinition extends ActionDefinition {

    private final int majorCost;

    private final int minorCost;

    private final HashMap<ResourceLocation, Integer> resourceCosts = new HashMap<>();

    private final double range;

    private final String kind;

    private final List<DamageComponent> damage;

    private final ActionTargeting targeting;

    public XTeamYActionDefinition(
        ResourceLocation id,
        int majorCost,
        int minorCost,
        HashMap<ResourceLocation, Integer> resourceCosts
    ) {
        this(id, majorCost, minorCost, resourceCosts, null, null, null, Double.NaN, null, null);
    }

    public XTeamYActionDefinition(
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

    public XTeamYActionDefinition(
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

    public XTeamYActionDefinition(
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
        this(id, majorCost, minorCost, resourceCosts, parentId, icon, animation, range, kind, damage, hitTick,
            null);
    }

    public XTeamYActionDefinition(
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
        Integer hitTick,
        ActionTargeting targeting
    ) {
        super(id, parentId, icon, animation, hitTick);

        if (majorCost < 0 || minorCost < 0)
            throw new IllegalArgumentException("action costs cannot be negative");

        this.majorCost = majorCost;

        this.minorCost = minorCost;

        this.range = range;

        this.kind = kind;

        this.damage = damage == null ? null : List.copyOf(damage);

        this.targeting = targeting;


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

    public int majorCost() {
        return majorCost;
    }

    public int minorCost() {
        return minorCost;
    }

    public HashMap<ResourceLocation, Integer> resourceCosts() {
        return new HashMap<>(resourceCosts);
    }

    public ActionCost cost() {
        return new ActionCost(majorCost, minorCost, resourceCosts);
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

    public ActionTargeting targeting() {
        return targeting;
    }

}
