package com.mantodea.minecrpg.engine.sync;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

public final class StateStore {
    private final HashMap<ResourceLocation, JsonObject> sections = new HashMap<>();

    private final HashMap<ResourceLocation, Long> sectionRevisions = new HashMap<>();

    private long revision;

    public long put(ResourceLocation section, JsonObject data) {
        Objects.requireNonNull(section, "section cannot be null");

        Objects.requireNonNull(data, "data cannot be null");

        sections.put(section, copy(data));

        revision++;

        sectionRevisions.put(section, revision);

        return revision;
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

    public long revision() {
        return revision;
    }

    public long sectionRevision(ResourceLocation section) {
        var sectionRevision = sectionRevisions.get(section);

        return sectionRevision == null ? 0 : sectionRevision;
    }

    public ArrayList<ResourceLocation> changedSince(long sinceRevision) {
        var changed = new ArrayList<ResourceLocation>();

        for (var entry : sectionRevisions.entrySet()) {
            if (entry.getValue() > sinceRevision)
                changed.add(entry.getKey());
        }

        return changed;
    }

    public void clear() {
        sections.clear();

        sectionRevisions.clear();

        revision = 0;
    }

    public int sectionCount() {
        return sections.size();
    }

    private JsonObject copy(JsonObject data) {
        return JsonParser.parseString(data.toString()).getAsJsonObject();
    }
}
