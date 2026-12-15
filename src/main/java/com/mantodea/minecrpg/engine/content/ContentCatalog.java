package com.mantodea.minecrpg.engine.content;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class ContentCatalog {
    private final HashMap<ResourceLocation, ContentType<?>> types = new HashMap<>();

    private final HashMap<ResourceLocation, ContentRegistry<?>> registries = new HashMap<>();

    public <T> void registerType(ContentType<T> type) {
        Objects.requireNonNull(type, "type cannot be null");

        if (types.containsKey(type.id()))
            throw new IllegalArgumentException("Duplicate content type: " + type.id());

        types.put(type.id(), type);

        registries.put(type.id(), new ContentRegistry<T>());
    }

    public <T> ContentRegistry<T> registry(ContentType<T> type) {
        return registryFor(type);
    }

    public <T> Optional<T> get(ContentType<T> type, ResourceLocation id) {
        return registryFor(type).get(id);
    }

    public <T> T require(ContentType<T> type, ResourceLocation id) {
        return registryFor(type).getOrThrow(id);
    }

    public <T> boolean contains(ContentType<T> type, ResourceLocation id) {
        return registryFor(type).contains(id);
    }

    public <T> ContentRegistry<T> load(Path dataRoot, ContentType<T> type) throws IOException {
        registryFor(type);

        var loaded = new JsonContentLoader<T>(type.parser()).load(dataRoot, type.directory());

        registries.put(type.id(), loaded);

        return loaded;
    }

    public void loadAll(Path dataRoot) throws IOException {
        for (var type : new ArrayList<>(types.values()))
            loadTyped(dataRoot, type);
    }

    private <T> void loadTyped(Path dataRoot, ContentType<T> type) throws IOException {
        load(dataRoot, type);
    }

    @SuppressWarnings("unchecked")
    private <T> ContentRegistry<T> registryFor(ContentType<T> type) {
        Objects.requireNonNull(type, "type cannot be null");

        if (types.get(type.id()) != type)
            throw new IllegalArgumentException("Content type is not registered: " + type.id());

        return (ContentRegistry<T>) registries.get(type.id());
    }

    public int typeCount() {
        return types.size();
    }
}
