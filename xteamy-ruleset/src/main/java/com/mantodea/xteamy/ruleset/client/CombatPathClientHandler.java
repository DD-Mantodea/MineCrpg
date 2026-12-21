package com.mantodea.xteamy.ruleset.client;

import com.mantodea.xteamy.ruleset.rules.combat.network.CombatPathPayload;


public final class CombatPathClientHandler {
    private CombatPathClientHandler() {}

    public static void handle(CombatPathPayload payload) {
        NpcAttackController.acceptServerPath(payload);
    }
}
