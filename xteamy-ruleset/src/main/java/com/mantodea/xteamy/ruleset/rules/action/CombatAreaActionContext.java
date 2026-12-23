package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.damage.DamageSegment;
import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;

import net.minecraft.util.RandomSource;

public record CombatAreaActionContext(
    CombatantState actor,
    List<CombatantState> targets,
    Map<String, Double> distances,
    Map<String, Boolean> lineOfSight,
    RandomSource random,
    int attackBonus,
    List<DamageSegment> damageSegments,
    HashMap<String, Double> damageMultipliers,
    double actionRange
) implements ActionContext {
    public CombatAreaActionContext {
        if (actor == null || targets == null || targets.isEmpty())
            throw new IllegalArgumentException("actor and targets are required");

        targets = List.copyOf(targets);
        distances = Map.copyOf(distances == null ? Map.of() : distances);
        lineOfSight = Map.copyOf(lineOfSight == null ? Map.of() : lineOfSight);
        damageSegments = damageSegments == null ? List.of() : List.copyOf(damageSegments);
        damageMultipliers = damageMultipliers == null ? new HashMap<>() : new HashMap<>(damageMultipliers);
    }

    @Override
    public String actorId() {
        return actor.id();
    }

    @Override
    public String targetId() {
        return targets.get(0).id();
    }

    @Override
    public double distance() {
        return distances.getOrDefault(targetId(), 0.0);
    }
}
