package com.mantodea.minecrpg.engine.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ActionCountsTest {
    @Test
    void spendsAvailableActions() {
        var counts = new ActionCounts(1, 1);

        assertTrue(counts.spend(1, 0));

        assertEquals(0, counts.majorActions());

        assertEquals(1, counts.minorActions());

        assertTrue(counts.spend(0, 1));

        assertEquals(0, counts.minorActions());
    }

    @Test
    void refusesInsufficientActionCountsWithoutChangingState() {
        var counts = new ActionCounts(1, 1);

        assertFalse(counts.spend(2, 0));

        assertEquals(1, counts.majorActions());

        assertFalse(counts.spend(0, 2));

        assertEquals(1, counts.minorActions());
    }

    @Test
    void addsTemporaryActionsAndResetsAtTurnStart() {
        var counts = new ActionCounts(1, 1);

        counts.add(1, 1);

        assertEquals(2, counts.majorActions());

        assertEquals(2, counts.minorActions());

        counts.reset(1, 1);

        assertEquals(1, counts.majorActions());

        assertEquals(1, counts.minorActions());
    }

    @Test
    void rejectsNegativeValues() {
        var counts = new ActionCounts(1, 1);

        assertThrows(IllegalArgumentException.class, () -> counts.spend(-1, 0));

        assertThrows(IllegalArgumentException.class, () -> counts.reset(0, -1));
    }
}
