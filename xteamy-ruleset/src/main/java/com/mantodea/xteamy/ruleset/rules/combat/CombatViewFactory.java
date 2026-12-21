package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;

import com.mantodea.xteamy.ruleset.rules.combat.CombatSession;
import java.util.Objects;

public final class CombatViewFactory {
    private CombatViewFactory() {}

    public static CombatView snapshot(CombatSession session) {
        Objects.requireNonNull(session, "session cannot be null");

        var viewOrder = new ArrayList<CombatantView>();

        for (var participant : session.order()) {
            viewOrder.add(new CombatantView(
                participant.id(),
                participant.side(),
                participant.hp(),
                participant.maxHp(),
                participant.ac(),
                participant.actionCounts().majorActions(),
                participant.actionCounts().minorActions(),
                participant.isDying(),
                participant.statuses().size()
            ));
        }

        var group = new ArrayList<String>();

        for (var participant : session.currentGroup())
            group.add(participant.id());

        return new CombatView(session.id(), session.round(), session.isActive(), group, viewOrder);
    }
}
