package com.mantodea.minecrpg.engine.content;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class ContentRegistry<T> {
    private final HashMap<ResourceLocation, T> entries = new HashMap<>();

    public void register(ResourceLocation id, T value) {
        Objects.requireNonNull(id, "id cannot be null");

        Objects.requireNonNull(value, "value cannot be null");

        if (entries.containsKey(id))
            throw new IllegalArgumentException("Duplicate content id: " + id);

        entries.put(id, value);
    }

    public Optional<T> get(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        return Optional.ofNullable(entries.get(id));
    }

    public T getOrThrow(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("Unknown content id: " + id));
    }

    public boolean contains(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        return entries.containsKey(id);
    }

    public ArrayList<T> all() {
        return new ArrayList<>(entries.values());
    }

    public int size() {
        return entries.size();
    }
}
