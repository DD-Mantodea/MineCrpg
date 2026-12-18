package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.engine.character.CharacterProfile;
import com.mantodea.minecrpg.engine.character.CharacterRules;
import com.mantodea.minecrpg.engine.combat.CombatantState;

import net.minecraft.util.RandomSource;

/**
 * Combat-specific action context. Attack modifiers are resolved through
 * CharacterRules before the action handler runs.
 */
public record CombatActionContext(
    CombatantState actor,
    CombatantState target,
    double distance,
    RandomSource random,
    int attackBonus,
    int damage,
    boolean lineOfSight
) implements ActionContext {
    public CombatActionContext {
        if (actor == null || target == null)
            throw new IllegalArgumentException("actor and target are required");

        if (!Double.isFinite(distance) || distance < 0)
            throw new IllegalArgumentException("distance must be non-negative");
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
        return create(profile, attributeId, actionHitBonus, actor, target, distance, damage, random, true);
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
        var attackBonus = CharacterRules.attackBonus(profile, attributeId, actionHitBonus);
        return new CombatActionContext(
            actor,
            target,
            distance,
            random,
            attackBonus,
            damage,
            lineOfSight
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
