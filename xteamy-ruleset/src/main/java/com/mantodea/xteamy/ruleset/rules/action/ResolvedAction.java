package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.List;

import com.mantodea.minecrpg.engine.action.ActionCost;
import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;





public record ResolvedAction(
    ResourceLocation id,
    String kind,
    String icon,
    ResourceLocation animation,
    double range,
    List<DamageComponent> damage,
    int majorCost,
    int minorCost,
    HashMap<ResourceLocation, Integer> resourceCosts,
    int hitTick,
    ActionTargeting targeting
) {
    public ActionCost cost() {
        return new ActionCost(majorCost, minorCost, resourceCosts);
    }
}
