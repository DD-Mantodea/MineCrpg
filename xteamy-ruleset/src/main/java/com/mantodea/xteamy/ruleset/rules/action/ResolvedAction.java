package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.List;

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
    int hitTick
) {}
