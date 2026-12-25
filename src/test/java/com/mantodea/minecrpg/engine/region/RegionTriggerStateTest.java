package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class RegionTriggerStateTest {
    @Test
    void roundTripsFiredOneShotTriggers() {
        var triggerId = UUID.fromString("70000000-0000-0000-0000-000000000001");
        var state = new RegionTriggerState();
        state.markFiredOnce(triggerId);

        var serialized = state.serializeNBT(null);
        var restored = new RegionTriggerState();
        restored.deserializeNBT(null, serialized);

        assertTrue(restored.isFiredOnce(triggerId));
    }

    @Test
    void clearRemovesPersistedTriggerState() {
        var triggerId = UUID.fromString("70000000-0000-0000-0000-000000000002");
        var state = new RegionTriggerState();
        state.markFiredOnce(triggerId);
        state.clear();

        assertFalse(state.isFiredOnce(triggerId));
    }
}
