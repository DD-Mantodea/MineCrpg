package com.mantodea.xteamy.ruleset.rules.action;

import java.util.ArrayList;
import java.util.List;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.action.ActionDefinition;
import com.mantodea.minecrpg.engine.damage.DamageSegment;

public final class CombatAreaActionHandler {
    private CombatAreaActionHandler() {}

    public static XTeamYActionResult execute(ActionDefinition action, ActionContext context) {
        if (!(context instanceof CombatAreaActionContext area))
            return XTeamYActionResult.failed("Invalid combat area context");

        var actor = area.actor();

        if (!actor.canAct())
            return XTeamYActionResult.failed("Actor cannot act");

        if (area.random() == null)
            return XTeamYActionResult.failed("Random source is missing");

        var hitCount = 0;
        var validTargetCount = 0;
        var totalDamage = 0;
        var hitSegments = new ArrayList<DamageSegment>();

        for (var target : area.targets()) {
            if (!target.canTakeTurn())
                continue;

            var lineOfSight = area.lineOfSight().getOrDefault(target.id(), false);

            if (!lineOfSight)
                continue;

            validTargetCount++;

            var roll = area.random().nextInt(20) + 1;
            var total = roll + area.attackBonus();

            if (total < target.ac())
                continue;

            var damage = DamageResolver.resolve(
                new ArrayList<>(area.damageSegments()),
                area.damageMultipliers()
            );

            target.applyDamage(damage);
            totalDamage += damage;
            hitCount++;

            for (var segment : area.damageSegments())
                hitSegments.add(new DamageSegment(
                    (int) Math.round(segment.amount() * area.damageMultipliers().getOrDefault(segment.damageType(), 1.0)),
                    segment.damageType()
                ));
        }

        if (hitCount > 0)
            return XTeamYActionResult.hit(totalDamage, hitSegments);

        if (validTargetCount > 0)
            return XTeamYActionResult.missed();

        return XTeamYActionResult.failed("No targets in area");
    }
}
