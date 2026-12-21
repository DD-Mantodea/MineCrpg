package com.mantodea.minecrpg.engine.derived;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class DerivedStatRegistry {
    private static final Map<ResourceLocation, DerivedStatDefinition> DEFINITIONS = new LinkedHashMap<>();

    private DerivedStatRegistry() {}

    public static synchronized void register(DerivedStatDefinition definition) {
        if (definition == null)
            throw new IllegalArgumentException("derived stat definition is required");

        if (DEFINITIONS.containsKey(definition.id()))
            throw new IllegalArgumentException("duplicate derived stat definition: " + definition.id());

        DEFINITIONS.put(definition.id(), definition);
    }

    public static synchronized Optional<DerivedStatDefinition> get(ResourceLocation id) {
        if (id == null)
            return Optional.empty();

        return Optional.ofNullable(DEFINITIONS.get(id));
    }

    public static synchronized DerivedStatDefinition require(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("unknown derived stat: " + id));
    }

    public static synchronized Collection<DerivedStatDefinition> definitions() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }
}
