package com.mantodea.xteamy.ruleset.rules.action;

import com.mantodea.minecrpg.engine.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.action.RacialActions;

public final class RacialActionRules {
    private RacialActionRules() {}

    public static void register() {
        RacialActions.register("xteamy_ruleset:werewolf", ActionDefinitions.CLAW_ATTACK_ID);
        RacialActions.register("minecrpg:werewolf", ActionDefinitions.CLAW_ATTACK_ID);
        RacialActions.register("werewolf", ActionDefinitions.CLAW_ATTACK_ID);
        RacialActions.register("xteamy_ruleset:half_elf", ActionDefinitions.UNARMED_ATTACK_ID);
        RacialActions.register("minecrpg:half_elf", ActionDefinitions.UNARMED_ATTACK_ID);
    }
}
