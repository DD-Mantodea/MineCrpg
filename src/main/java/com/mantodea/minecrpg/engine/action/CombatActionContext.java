package com.mantodea.minecrpg.engine.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.mantodea.minecrpg.engine.character.CharacterProfile;
import com.mantodea.minecrpg.engine.character.CharacterRules;
import com.mantodea.minecrpg.engine.combat.CombatantState;
import com.mantodea.minecrpg.engine.combat.DamageSegment;

import net.minecraft.util.RandomSource;

/**
 * Combat action context. Damage is a list of segments so one action can deal
 * multiple damage types and equipment can append further segments.
 */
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
        CharacterProfile profile,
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
        CharacterProfile profile,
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
        CharacterProfile profile,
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
        CharacterProfile profile,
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
        CharacterProfile profile,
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
        CharacterProfile profile,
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
        var attackBonus = CharacterRules.attackBonus(profile, attributeId, actionHitBonus);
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
