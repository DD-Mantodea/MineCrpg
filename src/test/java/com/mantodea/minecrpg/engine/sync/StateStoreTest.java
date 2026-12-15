package com.mantodea.minecrpg.engine.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;

class StateStoreTest {
    @Test
    void tracksRevisionsAndChangedSections() {
        var store = new StateStore();

        var player = new JsonObject();

        player.addProperty("hp", 10);

        var combat = new JsonObject();

        combat.addProperty("round", 1);

        assertEquals(1, store.put(id("player"), player));

        assertEquals(2, store.put(id("combat"), combat));

        assertEquals(2, store.revision());

        assertEquals(2, store.changedSince(0).size());

        assertEquals(1, store.changedSince(1).size());

        assertEquals(id("combat"), store.changedSince(1).get(0));

        assertTrue(store.contains(id("player")));

        assertEquals(10, store.get(id("player")).orElseThrow().get("hp").getAsInt());
    }

    @Test
    void returnsDefensiveCopiesAndClearsState() {
        var store = new StateStore();

        var data = new JsonObject();

        data.addProperty("value", 7);

        store.put(id("player"), data);

        data.addProperty("value", 99);

        assertEquals(7, store.get(id("player")).orElseThrow().get("value").getAsInt());

        store.clear();

        assertEquals(0, store.sectionCount());

        assertEquals(0, store.revision());

        assertEquals(0, store.changedSince(0).size());
    }

    private ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecrpg", path);
    }
}
