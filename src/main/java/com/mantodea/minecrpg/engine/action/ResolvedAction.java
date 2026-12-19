package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.List;

import net.minecraft.resources.ResourceLocation;

/**
 * Flattened action after walking its parent chain. Consumers use this instead
 * of re-implementing inheritance rules.
 */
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
