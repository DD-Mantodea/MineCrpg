package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.engine.combat.CombatantState;

/**
 * Minimal normal melee attack handler. Range and target state are validated
 * here; presentation and networking consume the returned ActionResult.
 */
public final class NormalAttackHandler {
    public static final double MELEE_RANGE = 1.5;

    private NormalAttackHandler() {}

    public static ActionResult execute(ActionDefinition action, ActionContext context) {
        if (!(context instanceof CombatActionContext combat))
            return ActionResult.failed("Invalid combat context");

        var actor = combat.actor();
        var target = combat.target();

        if (!actor.canAct())
            return ActionResult.failed("Actor cannot act");

        if (!target.canTakeTurn())
            return ActionResult.failed("Target cannot be attacked");

        if (combat.distance() > MELEE_RANGE)
            return ActionResult.failed("Target is out of range");

        if (!combat.lineOfSight())
            return ActionResult.failed("Line of sight blocked");

        if (combat.random() == null)
            return ActionResult.failed("Random source is missing");

        var roll = combat.random().nextInt(20) + 1;
        var total = roll + combat.attackBonus();

        if (total < target.ac())
            return ActionResult.missed();

        var damage = Math.max(0, combat.damage());
        target.applyDamage(damage);
        return ActionResult.hit(damage);
    }
}
