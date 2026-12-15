package com.mantodea.minecrpg.engine.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StatusTrackerTest {
    @Test
    void ticksTimedStatusAtRoundStartAndRemovesAtZero() {
        var tracker = new StatusTracker();

        tracker.put(new StatusState("burn", StatusDuration.ROUNDS, 2, 1));

        tracker.tickRoundStart();

        assertEquals(1, tracker.get("burn").remainingRounds());

        tracker.tickRoundStart();

        assertFalse(tracker.has("burn"));
    }

    @Test
    void restRemovesUntilRestOnly() {
        var tracker = new StatusTracker();

        tracker.put(new StatusState("timed", StatusDuration.ROUNDS, 3, 1));

        tracker.put(new StatusState("rest", StatusDuration.UNTIL_REST, 0, 1));

        tracker.put(new StatusState("permanent", StatusDuration.PERMANENT, 0, 1));

        tracker.rest();

        assertTrue(tracker.has("timed"));

        assertFalse(tracker.has("rest"));

        assertTrue(tracker.has("permanent"));
    }

    @Test
    void layersAreCappedWithoutCreatingAnotherInstance() {
        var tracker = new StatusTracker();

        tracker.put(new StatusState("poison", StatusDuration.ROUNDS, 2, 1));

        tracker.addLayers("poison", 3, 3);

        assertEquals(1, tracker.size());

        assertEquals(3, tracker.get("poison").layers());
    }
}
