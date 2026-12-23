package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiEvaluationType;

import com.mantodea.minecrpg.engine.action.ActionTargeting;

import net.minecraft.resources.ResourceLocation;

public record CombatActionDescriptor(
    ResourceLocation id,
    double range,
    ActionTargeting targeting,
    int hitTick,
    ResourceLocation animation,
    CombatAiEvaluationType evaluationType
) {
    public CombatActionDescriptor(
        ResourceLocation id,
        double range,
        ActionTargeting targeting,
        int hitTick,
        ResourceLocation animation
    ) {
        this(id, range, targeting, hitTick, animation, CombatAiEvaluationType.TARGET);
    }

    public CombatActionDescriptor {
        if (id == null || targeting == null)
            throw new IllegalArgumentException("combat action id and targeting are required");

        if (!Double.isFinite(range) || range < 0.0)
            throw new IllegalArgumentException("combat action range must be non-negative");

        if (hitTick < 0)
            throw new IllegalArgumentException("combat action hit tick cannot be negative");

        if (evaluationType == null)
            evaluationType = CombatAiEvaluationType.TARGET;
    }
}
