package com.mantodea.minecrpg.engine.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;

class ContentRegistryTest {
    @Test
    void registersAndRetrievesContentById() {
        var registry = new ContentRegistry<String>();

        var id = ResourceLocation.fromNamespaceAndPath("minecrpg", "attack");

        registry.register(id, "action");

        assertTrue(registry.contains(id));

        assertEquals(1, registry.size());

        assertSame("action", registry.getOrThrow(id));
    }

    @Test
    void rejectsDuplicateIds() {
        var registry = new ContentRegistry<String>();

        var id = ResourceLocation.fromNamespaceAndPath("minecrpg", "attack");

        registry.register(id, "first");

        assertThrows(IllegalArgumentException.class, () -> registry.register(id, "second"));
    }

    @Test
    void returnsEmptyForUnknownId() {
        var registry = new ContentRegistry<String>();

        var id = ResourceLocation.fromNamespaceAndPath("minecrpg", "unknown");

        assertFalse(registry.contains(id));

        assertTrue(registry.get(id).isEmpty());

        assertThrows(IllegalArgumentException.class, () -> registry.getOrThrow(id));
    }
}
