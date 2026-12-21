package com.mantodea.xteamy.ruleset.rules;

import com.mantodea.xteamy.ruleset.rules.combat.CombatPathStore;
import com.mantodea.xteamy.ruleset.rules.combat.CombatTurnService;
import com.mantodea.xteamy.ruleset.rules.combat.XTeamYCombatController;
import com.mantodea.xteamy.ruleset.rules.combat.network.CombatHudSync;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

public final class RulesetLifecycle {
    private RulesetLifecycle() {}

    public static void onServerStopping(ServerStoppingEvent event) {
        XTeamYCombatController.finishAllSessions();
        CombatTurnService.clearAll();
        CombatHudSync.clearAll();
        CombatPathStore.clearAll();
    }
}
