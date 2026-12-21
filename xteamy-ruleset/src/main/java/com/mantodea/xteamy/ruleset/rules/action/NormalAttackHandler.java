package com.mantodea.xteamy.ruleset.rules.action;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.action.ActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionResult;
import com.mantodea.xteamy.ruleset.rules.action.DamageResolver;
import java.util.ArrayList;





public final class NormalAttackHandler {
    public static final double MELEE_RANGE = 1.5;

    private NormalAttackHandler() {}

    public static double meleeRange() {
        return MELEE_RANGE;
    }

    public static XTeamYActionResult execute(ActionDefinition action, ActionContext context) {
        if (!(context instanceof CombatActionContext combat))
            return XTeamYActionResult.failed("Invalid combat context");

        var actor = combat.actor();
        var target = combat.target();

        if (!actor.canAct())
            return XTeamYActionResult.failed("Actor cannot act");

        if (!target.canTakeTurn())
            return XTeamYActionResult.failed("Target cannot be attacked");

        if (combat.distance() > combat.actionRange())
            return XTeamYActionResult.failed("Target is out of range");

        if (!combat.lineOfSight())
            return XTeamYActionResult.failed("Line of sight blocked");

        if (combat.random() == null)
            return XTeamYActionResult.failed("Random source is missing");

        var roll = combat.random().nextInt(20) + 1;
        var total = roll + combat.attackBonus();

        if (total < target.ac())
            return XTeamYActionResult.missed();

        var segments = combat.damageSegments();

        if (segments.isEmpty())
            return XTeamYActionResult.failed("Action has no damage segments");

        var damage = DamageResolver.resolve(new ArrayList<>(segments), combat.damageMultipliers());
        target.applyDamage(damage);
        return XTeamYActionResult.hit(damage, segments);
    }
}
