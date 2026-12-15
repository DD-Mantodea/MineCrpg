package com.mantodea.minecrpg.engine.lifecycle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

class ResetCoordinatorTest {
    @Test
    void resetsAllRegisteredComponents() {
        var coordinator = new ResetCoordinator();

        var resetOrder = new ArrayList<String>();

        coordinator.register(() -> resetOrder.add("player"));

        coordinator.register(() -> resetOrder.add("combat"));

        coordinator.resetAll();

        assertEquals(2, resetOrder.size());

        assertEquals("player", resetOrder.get(0));

        assertEquals("combat", resetOrder.get(1));

        assertEquals(2, coordinator.size());
    }

    @Test
    void resetsSameComponentWhenRegisteredMoreThanOnce() {
        var coordinator = new ResetCoordinator();

        var resets = new int[1];

        Resettable component = () -> resets[0]++;

        coordinator.register(component);

        coordinator.register(component);

        coordinator.resetAll();

        assertEquals(2, resets[0]);
    }

    @Test
    void rejectsNullComponent() {
        var coordinator = new ResetCoordinator();

        assertThrows(NullPointerException.class, () -> coordinator.register(null));
    }
}
