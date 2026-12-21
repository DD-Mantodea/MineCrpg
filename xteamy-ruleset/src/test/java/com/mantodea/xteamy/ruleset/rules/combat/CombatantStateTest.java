package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class CombatantStateTest {
    @Test
    void dyingStateKeepsTurnButDisablesActions() {
        var combatant = new CombatantState("dying", CombatSide.PARTY, 5, 10, 10, 1, 1);

        combatant.markDying();

        assertTrue(combatant.isDying());

        assertTrue(combatant.canTakeTurn());

        assertFalse(combatant.canAct());

        assertEquals(0, combatant.hp());
    }

    @Test
    void secondFailedDyingCheckKillsParticipant() {
        var combatant = new CombatantState("dying", CombatSide.PARTY, 5, 10, 10, 1, 1);

        combatant.markDying();

        combatant.recordDyingCheck(false);

        assertFalse(combatant.isDead());

        combatant.recordDyingCheck(false);

        assertTrue(combatant.isDead());

        assertFalse(combatant.canTakeTurn());
    }

    @Test
    void dyingCheckUsesWillModifierAndAccumulatesFailures() {
        var strong = new CombatantState("strong", CombatSide.PARTY, 5, 10, 10, 1, 1, 100);

        strong.markDying();

        assertTrue(strong.rollDyingCheck(new Random(1)));

        assertFalse(strong.isDead());

        var weak = new CombatantState("weak", CombatSide.PARTY, 5, 10, 10, 1, 1, -100);

        weak.markDying();

        assertFalse(weak.rollDyingCheck(new Random(1)));

        assertFalse(weak.isDead());

        assertFalse(weak.rollDyingCheck(new Random(1)));

        assertTrue(weak.isDead());
    }

    @Test
    void unconsciousAndDeadParticipantsCannotTakeTurns() {
        var unconscious = new CombatantState("unconscious", CombatSide.ENEMY, 5, 10, 10, 1, 1);

        unconscious.markUnconscious();

        assertFalse(unconscious.canTakeTurn());

        var dead = new CombatantState("dead", CombatSide.ENEMY, 5, 10, 10, 1, 1);

        dead.markDead();

        assertFalse(dead.canTakeTurn());
    }
}
