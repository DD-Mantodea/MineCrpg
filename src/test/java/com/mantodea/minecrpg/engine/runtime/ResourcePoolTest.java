package com.mantodea.minecrpg.engine.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ResourcePoolTest {
    @Test
    void spendsAndRestoresResources() {
        var pool = new ResourcePool(3);

        assertTrue(pool.spend(2));

        assertEquals(1.0, pool.current());

        assertFalse(pool.spend(2));

        assertEquals(1.0, pool.current());

        pool.restore(2);

        assertEquals(3.0, pool.current());
    }

    @Test
    void restoresToMaximum() {
        var pool = new ResourcePool(0, 5);

        pool.restore(3);

        assertEquals(3.0, pool.current());

        pool.restoreToMax();

        assertEquals(5.0, pool.current());
    }

    @Test
    void rejectsInvalidInitialState() {
        assertThrows(IllegalArgumentException.class, () -> new ResourcePool(-1));

        assertThrows(IllegalArgumentException.class, () -> new ResourcePool(5, 3));
    }
}
