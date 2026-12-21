package com.mantodea.xteamy.ruleset.rules.action;

import com.mantodea.xteamy.ruleset.rules.action.ActionContext;
import com.mantodea.xteamy.ruleset.rules.action.ActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.ActionResult;
import com.mantodea.xteamy.ruleset.rules.action.DamageResolver;
import java.util.ArrayList;





public final class NormalAttackHandler {
    public static final double MELEE_RANGE = 1.5;

    private NormalAttackHandler() {}

    public static double meleeRange() {
        return MELEE_RANGE;
    }

    public static ActionResult execute(ActionDefinition action, ActionContext context) {
        if (!(context instanceof CombatActionContext combat))
            return ActionResult.failed("Invalid combat context");

        var actor = combat.actor();
        var target = combat.target();

        if (!actor.canAct())
            return ActionResult.failed("Actor cannot act");

        if (!target.canTakeTurn())
            return ActionResult.failed("Target cannot be attacked");

        if (combat.distance() > combat.actionRange())
            return ActionResult.failed("Target is out of range");

        if (!combat.lineOfSight())
            return ActionResult.failed("Line of sight blocked");

        if (combat.random() == null)
            return ActionResult.failed("Random source is missing");

        var roll = combat.random().nextInt(20) + 1;
        var total = roll + combat.attackBonus();

        if (total < target.ac())
            return ActionResult.missed();

        var segments = combat.damageSegments();

        if (segments.isEmpty())
            return ActionResult.failed("Action has no damage segments");

        var damage = DamageResolver.resolve(new ArrayList<>(segments), combat.damageMultipliers());
        target.applyDamage(damage);
        return ActionResult.hit(damage, segments);
    }
}
