package com.mantodea.xteamy.ruleset.rules.turn;

import com.mantodea.minecrpg.engine.turn.TurnRules;
import com.mantodea.minecrpg.engine.turn.TurnRulesProvider;

public final class XTeamYTurnRules implements TurnRulesProvider {
    private XTeamYTurnRules() {}

    public static void register() {
        TurnRules.register(new XTeamYTurnRules());
    }

    @Override
    public double defaultMovement() {
        return 9.0;
    }

    @Override
    public int exitCooldownTicks() {
        return 120;
    }

    @Override
    public double localTurnRadius() {
        return 18.0;
    }

    @Override
    public int baseMajorActions() {
        return 1;
    }

    @Override
    public int baseMinorActions() {
        return 1;
    }
}
