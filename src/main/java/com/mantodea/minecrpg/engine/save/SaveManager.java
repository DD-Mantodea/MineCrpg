package com.mantodea.minecrpg.engine.save;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

public final class SaveManager {
    private static final int FORMAT_VERSION = 1;

    private final Path file;

    private final HashMap<ResourceLocation, JsonObject> sections = new HashMap<>();

    public SaveManager(Path file) {
        this.file = Objects.requireNonNull(file, "file cannot be null");
    }

    public void put(ResourceLocation section, JsonObject data) {
        Objects.requireNonNull(section, "section cannot be null");

        Objects.requireNonNull(data, "data cannot be null");

        sections.put(section, copy(data));
    }

    public Optional<JsonObject> get(ResourceLocation section) {
        Objects.requireNonNull(section, "section cannot be null");

        var data = sections.get(section);

        return data == null ? Optional.empty() : Optional.of(copy(data));
    }

    public boolean contains(ResourceLocation section) {
        Objects.requireNonNull(section, "section cannot be null");

        return sections.containsKey(section);
    }

    public void remove(ResourceLocation section) {
        Objects.requireNonNull(section, "section cannot be null");

        sections.remove(section);
    }

    public void clear() {
        sections.clear();
    }

    public int sectionCount() {
        return sections.size();
    }

    public Path file() {
        return file;
    }

    public void save() throws IOException {
        var root = new JsonObject();

        root.addProperty("version", FORMAT_VERSION);

        var sectionObject = new JsonObject();

        for (var entry : sections.entrySet())
            sectionObject.add(entry.getKey().toString(), copy(entry.getValue()));

        root.add("sections", sectionObject);

        var parent = file.getParent();

        if (parent != null)
            Files.createDirectories(parent);

        Files.writeString(file, root.toString(), StandardCharsets.UTF_8);
    }

    public boolean load() throws IOException {
        if (!Files.exists(file)) {
            sections.clear();

            return false;
        }

        var root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));

        if (!root.isJsonObject())
            throw new IllegalArgumentException("Save file root must be an object");

        var rootObject = root.getAsJsonObject();

        if (!rootObject.has("version") || rootObject.get("version").getAsInt() != FORMAT_VERSION)
            throw new IllegalArgumentException("Unsupported save format version");

        if (!rootObject.has("sections") || !rootObject.get("sections").isJsonObject())
            throw new IllegalArgumentException("Save file sections must be an object");

        var loaded = new HashMap<ResourceLocation, JsonObject>();

        for (var entry : rootObject.getAsJsonObject("sections").entrySet()) {
            if (!entry.getValue().isJsonObject())
                throw new IllegalArgumentException("Save section must be an object: " + entry.getKey());

            loaded.put(parseSection(entry.getKey()), copy(entry.getValue().getAsJsonObject()));
        }

        sections.clear();

        sections.putAll(loaded);

        return true;
    }

    private ResourceLocation parseSection(String value) {
        var separatorIndex = value.indexOf(':');

        if (separatorIndex <= 0 || separatorIndex == value.length() - 1)
            throw new IllegalArgumentException("Invalid save section id: " + value);

        return ResourceLocation.fromNamespaceAndPath(
            value.substring(0, separatorIndex),
            value.substring(separatorIndex + 1)
        );
    }

    private JsonObject copy(JsonObject data) {
        return JsonParser.parseString(data.toString()).getAsJsonObject();
    }
}
