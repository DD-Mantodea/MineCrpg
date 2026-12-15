package com.mantodea.minecrpg.engine.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class ContentCatalogTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsMultipleContentTypesIntoIndependentRegistries() throws IOException {
        var actionType = new ContentType<String>(
            id("action"),
            "action",
            json -> json.get("name").getAsString()
        );

        var statType = new ContentType<Integer>(
            id("stat"),
            "stat",
            json -> json.get("value").getAsInt()
        );

        write("data/minecrpg/action/attack.json", "{\"name\":\"attack\"}");

        write("data/minecrpg/stat/hp.json", "{\"value\":10}");

        var catalog = new ContentCatalog();

        catalog.registerType(actionType);

        catalog.registerType(statType);

        catalog.loadAll(tempDir.resolve("data"));

        assertEquals(2, catalog.typeCount());

        assertEquals("attack", catalog.get(actionType, id("attack")).orElseThrow());

        assertEquals(10, catalog.get(statType, id("hp")).orElseThrow());

        assertEquals(1, catalog.registry(actionType).size());

        assertTrue(catalog.registry(statType).contains(id("hp")));

        assertEquals("attack", catalog.require(actionType, id("attack")));

        assertTrue(catalog.contains(statType, id("hp")));

        assertThrows(
            IllegalArgumentException.class,
            () -> catalog.require(actionType, id("missing"))
        );
    }

    @Test
    void rejectsDuplicateContentTypes() {
        var type = new ContentType<String>(id("action"), "action", JsonObject::toString);

        var catalog = new ContentCatalog();

        catalog.registerType(type);

        assertThrows(
            IllegalArgumentException.class,
            () -> catalog.registerType(new ContentType<String>(id("action"), "action", JsonObject::toString))
        );
    }

    @Test
    void rejectsLoadingUnregisteredType() {
        var type = new ContentType<String>(id("action"), "action", JsonObject::toString);

        var catalog = new ContentCatalog();

        assertThrows(IllegalArgumentException.class, () -> catalog.load(tempDir.resolve("data"), type));
    }

    private ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecrpg", path);
    }

    private void write(String relativePath, String content) throws IOException {
        var file = tempDir.resolve(relativePath);

        Files.createDirectories(file.getParent());

        Files.writeString(file, content, StandardCharsets.UTF_8);
    }
}
