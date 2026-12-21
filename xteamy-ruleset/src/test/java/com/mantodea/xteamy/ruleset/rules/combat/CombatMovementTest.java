package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.runtime.ValueBudget;

class CombatMovementTest {
    @Test
    void sumsBaseAndTerrainCostsWithinBudget() {
        var steps = new ArrayList<Integer>(List.of(2, 3, 1));

        assertEquals(6, CombatMovement.totalCost(steps));

        var budget = new ValueBudget(6);

        assertTrue(CombatMovement.canTraverse(steps, budget));

        assertTrue(CombatMovement.traverse(steps, budget));

        assertEquals(0, budget.remaining());

        assertFalse(CombatMovement.traverse(steps, budget));
    }

    @Test
    void resetRestoresMovementAllowance() {
        var budget = new ValueBudget(6);

        budget.spend(4);

        assertEquals(2, budget.remaining());

        budget.reset();

        assertEquals(6, budget.remaining());
    }

    @Test
    void rejectsInvalidCosts() {
        var steps = new ArrayList<Integer>();

        steps.add(-1);

        assertThrows(IllegalArgumentException.class, () -> CombatMovement.totalCost(steps));

        var budget = new ValueBudget(6);

        assertThrows(IllegalArgumentException.class, () -> budget.spend(-1));
    }
}
