package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;

class RegionTriggerStateTest {
    @Test
    void roundTripsFiredOneShotTriggers() {
        var triggerId = ResourceLocation.fromNamespaceAndPath("minecrpg", "door");
        var state = new RegionTriggerState();
        state.markFiredOnce(triggerId);

        var serialized = state.serializeNBT(null);
        var restored = new RegionTriggerState();
        restored.deserializeNBT(null, serialized);

        assertTrue(restored.isFiredOnce(triggerId));
    }

    @Test
    void clearRemovesPersistedTriggerState() {
        var triggerId = ResourceLocation.fromNamespaceAndPath("minecrpg", "door");
        var state = new RegionTriggerState();
        state.markFiredOnce(triggerId);
        state.clear();

        assertFalse(state.isFiredOnce(triggerId));
    }
}
