package com.mantodea.minecrpg.engine.resource;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class ResourceRegistry {
    private static final Map<ResourceLocation, ResourceDefinition> DEFINITIONS = new LinkedHashMap<>();

    private ResourceRegistry() {}

    public static synchronized void register(ResourceDefinition definition) {
        if (definition == null)
            throw new IllegalArgumentException("resource definition is required");

        if (DEFINITIONS.containsKey(definition.id()))
            throw new IllegalArgumentException("duplicate resource definition: " + definition.id());

        DEFINITIONS.put(definition.id(), definition);
    }

    public static synchronized Optional<ResourceDefinition> get(ResourceLocation id) {
        if (id == null)
            return Optional.empty();

        return Optional.ofNullable(DEFINITIONS.get(id));
    }

    public static synchronized ResourceDefinition require(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("unknown resource: " + id));
    }

    public static synchronized Collection<ResourceDefinition> definitions() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }
}
