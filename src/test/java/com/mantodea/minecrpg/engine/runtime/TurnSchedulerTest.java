package com.mantodea.minecrpg.engine.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class TurnSchedulerTest {
    @Test
    void advancesTurnsAndRounds() {
        var order = new ArrayList<String>();

        order.add("player");

        order.add("enemy");

        var scheduler = new TurnScheduler<>(order);

        assertEquals("player", scheduler.current());

        assertEquals(1, scheduler.round());

        assertFalse(scheduler.advance());

        assertEquals("enemy", scheduler.current());

        assertEquals(1, scheduler.round());

        assertTrue(scheduler.advance());

        assertEquals("player", scheduler.current());

        assertEquals(2, scheduler.round());
    }

    @Test
    void resetReturnsToFirstTurnAndRound() {
        var scheduler = new TurnScheduler<>(new ArrayList<>(List.of("player", "enemy")));

        scheduler.advance();

        scheduler.advance();

        scheduler.reset();

        assertEquals("player", scheduler.current());

        assertEquals(0, scheduler.index());

        assertEquals(1, scheduler.round());
    }

    @Test
    void rejectsEmptyOrder() {
        assertThrows(IllegalArgumentException.class, () -> new TurnScheduler<>(new ArrayList<String>()));
    }
}
