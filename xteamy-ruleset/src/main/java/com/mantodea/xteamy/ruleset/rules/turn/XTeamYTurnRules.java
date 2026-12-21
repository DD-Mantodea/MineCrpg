package com.mantodea.xteamy.ruleset.rules.turn;

import com.mantodea.minecrpg.engine.turn.TurnModeConfigProvider;
import com.mantodea.minecrpg.engine.turn.TurnParticipantRulesProvider;
import com.mantodea.minecrpg.engine.turn.TurnRules;

public final class XTeamYTurnRules implements TurnParticipantRulesProvider, TurnModeConfigProvider {
    private XTeamYTurnRules() {}

    public static void register() {
        var rules = new XTeamYTurnRules();

        TurnRules.register(rules);
        TurnRules.registerMode(rules);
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
