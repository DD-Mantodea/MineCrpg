package com.mantodea.minecrpg.engine.save;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;

class SaveManagerTest {
    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsSections() throws IOException {
        var file = tempDir.resolve("save.json");

        var manager = new SaveManager(file);

        var player = new JsonObject();

        player.addProperty("hp", 12);

        var combat = new JsonObject();

        combat.addProperty("round", 3);

        manager.put(id("player"), player);

        manager.put(id("combat"), combat);

        manager.save();

        var loaded = new SaveManager(file);

        assertTrue(loaded.load());

        assertEquals(2, loaded.sectionCount());

        assertEquals(12, loaded.get(id("player")).orElseThrow().get("hp").getAsInt());

        assertEquals(3, loaded.get(id("combat")).orElseThrow().get("round").getAsInt());
    }

    @Test
    void returnsFalseAndClearsWhenSaveFileIsMissing() throws IOException {
        var manager = new SaveManager(tempDir.resolve("missing.json"));

        manager.put(id("player"), new JsonObject());

        assertFalse(manager.load());

        assertEquals(0, manager.sectionCount());
    }

    @Test
    void returnsDefensiveCopies() {
        var manager = new SaveManager(tempDir.resolve("save.json"));

        var original = new JsonObject();

        original.addProperty("hp", 10);

        manager.put(id("player"), original);

        original.addProperty("hp", 99);

        var read = manager.get(id("player")).orElseThrow();

        assertEquals(10, read.get("hp").getAsInt());

        read.addProperty("hp", 1);

        assertEquals(10, manager.get(id("player")).orElseThrow().get("hp").getAsInt());
    }

    @Test
    void rejectsUnsupportedVersion() throws IOException {
        var file = tempDir.resolve("bad-version.json");

        Files.writeString(file, "{\"version\":2,\"sections\":{}}", StandardCharsets.UTF_8);

        var manager = new SaveManager(file);

        assertThrows(IllegalArgumentException.class, manager::load);
    }

    @Test
    void rejectsNonObjectSection() throws IOException {
        var file = tempDir.resolve("bad-section.json");

        Files.writeString(
            file,
            "{\"version\":1,\"sections\":{\"minecrpg:player\":[]}}",
            StandardCharsets.UTF_8
        );

        var manager = new SaveManager(file);

        assertThrows(IllegalArgumentException.class, manager::load);
    }

    private ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecrpg", path);
    }
}
