package com.mantodea.xteamy.ruleset.rules.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.mantodea.minecrpg.engine.characterdata.CharacterDataManager;
import com.mantodea.minecrpg.engine.damage.DamageSegment;
import com.mantodea.minecrpg.engine.action.ActionContext;
import net.minecraft.world.entity.LivingEntity;
import com.mantodea.xteamy.ruleset.content.character.XTeamYCharacterFields;
import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;

import net.minecraft.util.RandomSource;





public record CombatActionContext(
    CombatantState actor,
    CombatantState target,
    double distance,
    RandomSource random,
    int attackBonus,
    List<DamageSegment> damageSegments,
    HashMap<String, Double> damageMultipliers,
    boolean lineOfSight,
    double actionRange
) implements ActionContext {
    public CombatActionContext {
        if (actor == null || target == null)
            throw new IllegalArgumentException("actor and target are required");

        if (!Double.isFinite(distance) || distance < 0)
            throw new IllegalArgumentException("distance must be non-negative");

        damageSegments = damageSegments == null ? List.of() : List.copyOf(damageSegments);
        damageMultipliers = damageMultipliers == null ? new HashMap<>() : new HashMap<>(damageMultipliers);
    }

    public static CombatActionContext create(
        LivingEntity profile,
        String attributeId,
        int actionHitBonus,
        CombatantState actor,
        CombatantState target,
        double distance,
        int damage,
        RandomSource random
    ) {
        return createSingle(profile, attributeId, actionHitBonus, actor, target, distance, damage, random, "physical", true);
    }

    public static CombatActionContext create(
        LivingEntity profile,
        String attributeId,
        int actionHitBonus,
        CombatantState actor,
        CombatantState target,
        double distance,
        int damage,
        RandomSource random,
        boolean lineOfSight
    ) {
        return createSingle(profile, attributeId, actionHitBonus, actor, target, distance, damage, random, "physical", lineOfSight);
    }

    public static CombatActionContext createSingle(
        LivingEntity profile,
        String attributeId,
        int actionHitBonus,
        CombatantState actor,
        CombatantState target,
        double distance,
        int damage,
        RandomSource random,
        String damageType,
        boolean lineOfSight
    ) {
        var segments = new ArrayList<DamageSegment>();
        segments.add(new DamageSegment(Math.max(0, damage), damageType == null || damageType.isBlank() ? "physical" : damageType));
        return create(profile, attributeId, actionHitBonus, actor, target, distance, segments, random, lineOfSight);
    }

    public static CombatActionContext create(
        LivingEntity profile,
        String attributeId,
        int actionHitBonus,
        CombatantState actor,
        CombatantState target,
        double distance,
        List<DamageSegment> damageSegments,
        RandomSource random,
        boolean lineOfSight
    ) {
        return create(profile, attributeId, actionHitBonus, actor, target, distance, damageSegments, new HashMap<>(), random, lineOfSight);
    }

    public static CombatActionContext create(
        LivingEntity profile,
        String attributeId,
        int actionHitBonus,
        CombatantState actor,
        CombatantState target,
        double distance,
        List<DamageSegment> damageSegments,
        HashMap<String, Double> damageMultipliers,
        RandomSource random,
        boolean lineOfSight
    ) {
        return create(profile, attributeId, actionHitBonus, actor, target, distance,
            damageSegments, damageMultipliers, random, lineOfSight, 1.5);
    }

    public static CombatActionContext create(
        LivingEntity profile,
        String attributeId,
        int actionHitBonus,
        CombatantState actor,
        CombatantState target,
        double distance,
        List<DamageSegment> damageSegments,
        HashMap<String, Double> damageMultipliers,
        RandomSource random,
        boolean lineOfSight,
        double actionRange
    ) {
        var attackBonus = (int) CharacterDataManager.getAttribute(profile, XTeamYCharacterFields.BODY) - 3 + actionHitBonus;
        return new CombatActionContext(
            actor,
            target,
            distance,
            random,
            attackBonus,
            damageSegments,
            damageMultipliers,
            lineOfSight,
            Double.isFinite(actionRange) && actionRange > 0 ? actionRange : 1.5
        );
    }

    @Override
    public String actorId() {
        return actor.id();
    }

    @Override
    public String targetId() {
        return target.id();
    }
}
