package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSide;
import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSession;

class CombatViewFactoryTest {
    @Test
    void snapshotsTurnOrderAndActiveGroup() {
        var party = new CombatantState("party", CombatSide.PARTY, 10, 10, 10, 1, 1);

        var enemy = new CombatantState("enemy", CombatSide.ENEMY, 8, 10, 10, 1, 1);

        var session = new CombatSession("fight", new ArrayList<>(List.of(party, enemy)), new Random(1));

        session.start();

        var view = CombatViewFactory.snapshot(session);

        assertEquals("fight", view.sessionId());

        assertEquals(1, view.round());

        assertTrue(view.active());

        assertEquals(1, view.currentGroup().size());

        assertEquals("party", view.currentGroup().get(0));

        assertEquals(2, view.order().size());
    }
}
