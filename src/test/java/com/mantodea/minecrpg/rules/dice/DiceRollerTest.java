package com.mantodea.minecrpg.rules.dice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DiceRollerTest {
    @Test
    void rollsRequestedNumberOfDice() {
        var result = DiceRoller.roll(6, 20);

        assertEquals(6, result.values().size());

        assertEquals(result.values().stream().mapToInt(Integer::intValue).sum(), result.total());
    }

    @Test
    void resultsStayWithinSides() {
        var result = DiceRoller.roll(100, 6);

        assertTrue(result.values().stream().allMatch(value -> value >= 1 && value <= 6));
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> DiceRoller.roll(0, 6));

        assertThrows(IllegalArgumentException.class, () -> DiceRoller.roll(1, 0));
    }
}
