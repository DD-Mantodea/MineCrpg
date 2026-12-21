package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSession;
import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSide;

class SimpleCombatAiTest {
    @Test
    void selectsReachableOpposingParticipant() {
        var party = new CombatantState("party", CombatSide.PARTY, 10, 10, 10, 1, 1);

        var enemy = new CombatantState("enemy", CombatSide.ENEMY, 8, 10, 10, 1, 1);

        var session = new CombatSession("fight", new ArrayList<>(List.of(party, enemy)), new Random(1));

        session.start();

        var target = SimpleCombatAi.chooseTarget(session, enemy, participant -> participant == party);

        assertEquals(party, target.orElseThrow());

        assertTrue(SimpleCombatAi.chooseTarget(session, enemy, participant -> false).isEmpty());
    }

    @Test
    void skipsInactiveParticipants() {
        var party = new CombatantState("party", CombatSide.PARTY, 10, 10, 10, 1, 1);

        var enemy = new CombatantState("enemy", CombatSide.ENEMY, 8, 10, 10, 1, 1);

        var session = new CombatSession("fight", new ArrayList<>(List.of(party, enemy)), new Random(1));

        session.start();

        party.markDead();

        assertTrue(SimpleCombatAi.chooseTarget(session, enemy, participant -> true).isEmpty());
    }
}
