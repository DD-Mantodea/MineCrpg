package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class CombatSessionTest {
    @Test
    void groupsPartyMembersAndLetsEnemiesActIndividually() {
        var partyA = combatant("party-a", CombatSide.PARTY, 10);

        var partyB = combatant("party-b", CombatSide.PARTY, 9);

        var enemy = combatant("enemy", CombatSide.ENEMY, 8);

        var session = new CombatSession("fight", list(partyA, partyB, enemy), new Random(1));

        session.start();

        assertEquals(2, session.currentGroup().size());

        assertTrue(session.canBeginTurn(partyA));

        assertTrue(session.canBeginTurn(partyB));

        assertTrue(session.beginTurn(partyA));

        assertTrue(session.endTurn(partyA));

        assertEquals(2, session.currentGroup().size());

        assertTrue(session.beginTurn(partyB));

        assertTrue(session.endTurn(partyB));

        assertEquals(1, session.currentGroup().size());

        assertEquals("enemy", session.currentGroup().get(0).id());

        assertTrue(session.beginTurn(enemy));

        assertTrue(session.endTurn(enemy));

        assertEquals(2, session.round());

        assertEquals(2, session.currentGroup().size());
    }

    @Test
    void newParticipantJoinsOnTheNextRound() {
        var party = combatant("party", CombatSide.PARTY, 10);

        var enemy = combatant("enemy", CombatSide.ENEMY, 8);

        var session = new CombatSession("fight", list(party, enemy), new Random(1));

        session.start();

        var late = combatant("late", CombatSide.PARTY, 4);

        session.addParticipant(late);

        assertEquals(1, session.pendingJoinCount());

        assertFalse(session.currentGroup().contains(late));

        finishCurrentRound(session, party, enemy);

        assertEquals(2, session.round());

        assertTrue(session.order().contains(late));

        assertEquals(0, session.pendingJoinCount());

        while (session.round() == 2) {
            for (var member : new ArrayList<>(session.currentGroup())) {
                if (!member.canTakeTurn())
                    continue;

                session.beginTurn(member);

                session.endTurn(member);
            }
        }

        assertTrue(session.order().contains(late));
    }

    @Test
    void rescueActionConsumesMajorActionAndRevivesDyingAlly() {
        var rescuer = combatant("rescuer", CombatSide.PARTY, 10);

        var target = combatant("target", CombatSide.PARTY, 9);

        var enemy = combatant("enemy", CombatSide.ENEMY, 8);

        var session = new CombatSession("fight", list(rescuer, target, enemy), new Random(1));

        session.start();

        target.markDying();

        assertTrue(session.rescue(rescuer, target, true));

        assertFalse(target.isDying());

        assertEquals(1, target.hp());

        assertEquals(0, rescuer.actionCounts().majorActions());

        assertFalse(session.rescue(rescuer, target, true));
    }

    @Test
    void finishesWhenOneSideCannotContinue() {
        var party = combatant("party", CombatSide.PARTY, 10);

        var enemy = combatant("enemy", CombatSide.ENEMY, 8);

        var session = new CombatSession("fight", list(party, enemy), new Random(1));

        session.start();

        enemy.markDead();

        assertTrue(session.endTurn(party));

        assertTrue(session.isFinished());
    }

    @Test
    void appliesConfiguredSpecialEndCondition() {
        var party = combatant("party", CombatSide.PARTY, 10);

        var enemy = combatant("enemy", CombatSide.ENEMY, 8);

        var session = new CombatSession(
            "fight",
            list(party, enemy),
            new Random(1),
            current -> current.round() == 1
        );

        session.start();

        assertTrue(session.isFinished());
    }

    @Test
    void turnStartRestoresActions() {
        var party = combatant("party", CombatSide.PARTY, 10);

        var enemy = combatant("enemy", CombatSide.ENEMY, 8);

        var session = new CombatSession("fight", list(party, enemy), new Random(1));

        session.start();

        assertTrue(session.beginTurn(party));

        assertTrue(party.actionCounts().spend(1, 0));

        assertEquals(0, party.actionCounts().majorActions());

        assertTrue(session.endTurn(party));

        assertTrue(session.beginTurn(enemy));

        assertTrue(session.endTurn(enemy));

        assertTrue(session.beginTurn(party));

        assertEquals(1, party.actionCounts().majorActions());
    }

    private void finishCurrentRound(CombatSession session, CombatantState party, CombatantState enemy) {
        assertTrue(session.beginTurn(party));

        assertTrue(session.endTurn(party));

        assertTrue(session.beginTurn(enemy));

        assertTrue(session.endTurn(enemy));
    }

    private CombatantState combatant(String id, CombatSide side, int agility) {
        return new CombatantState(id, side, agility, 10, 10, 1, 1);
    }

    private ArrayList<CombatantState> list(CombatantState... participants) {
        return new ArrayList<>(List.of(participants));
    }
}
