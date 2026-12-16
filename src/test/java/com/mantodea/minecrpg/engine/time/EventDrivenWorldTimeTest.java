package com.mantodea.minecrpg.engine.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EventDrivenWorldTimeTest {
    @Test
    void changesOnlyThroughExplicitEvents() {
        var time = new EventDrivenWorldTime(0);

        assertEquals(0, time.day());

        assertEquals(0, time.timeOfDay());

        time.setTimeOfDay(6000);

        assertEquals(6000, time.timeOfDay());

        time.setDay(2);

        assertEquals(2, time.day());

        assertEquals(6000, time.timeOfDay());

        time.advanceByEvent(18000);

        assertEquals(3, time.day());

        assertEquals(0, time.timeOfDay());
    }

    @Test
    void rejectsInvalidTimeValues() {
        var time = new EventDrivenWorldTime(0);

        assertThrows(IllegalArgumentException.class, () -> time.setTimeOfDay(-1));

        assertThrows(IllegalArgumentException.class, () -> time.setDay(-1));

        assertThrows(IllegalArgumentException.class, () -> time.advanceByEvent(-1));
    }
}
