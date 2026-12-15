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

class JsonContentLoaderTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsNamespacedJsonFilesIntoRegistry() throws IOException {
        write("data/minecrpg/action/attack.json", "{\"name\":\"attack\"}");

        write("data/other/action/nested/heal.json", "{\"name\":\"heal\"}");

        var loader = new JsonContentLoader<String>(json -> json.get("name").getAsString());

        var registry = loader.load(tempDir.resolve("data"), "action");

        assertEquals(2, registry.size());

        assertEquals("attack", registry.getOrThrow(ResourceLocation.fromNamespaceAndPath("minecrpg", "attack")));

        assertEquals("heal", registry.getOrThrow(ResourceLocation.fromNamespaceAndPath("other", "nested/heal")));
    }

    @Test
    void ignoresNonJsonAndOtherDirectories() throws IOException {
        write("data/minecrpg/action/attack.json", "{\"name\":\"attack\"}");

        write("data/minecrpg/other/ignored.json", "{\"name\":\"ignored\"}");

        write("data/minecrpg/action/readme.txt", "ignored");

        var loader = new JsonContentLoader<String>(JsonObject::toString);

        var registry = loader.load(tempDir.resolve("data"), "action");

        assertTrue(registry.contains(ResourceLocation.fromNamespaceAndPath("minecrpg", "attack")));

        assertEquals(1, registry.size());
    }

    @Test
    void rejectsNonObjectJsonAndInvalidParserResults() throws IOException {
        write("data/minecrpg/action/invalid.json", "[]");

        var loader = new JsonContentLoader<String>(JsonObject::toString);

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load(tempDir.resolve("data"), "action")
        );
    }

    @Test
    void rejectsMissingContentRoot() {
        var loader = new JsonContentLoader<String>(JsonObject::toString);

        assertThrows(IOException.class, () -> loader.load(tempDir.resolve("missing"), "action"));
    }

    private void write(String relativePath, String content) throws IOException {
        var file = tempDir.resolve(relativePath);

        Files.createDirectories(file.getParent());

        Files.writeString(file, content, StandardCharsets.UTF_8);
    }
}
