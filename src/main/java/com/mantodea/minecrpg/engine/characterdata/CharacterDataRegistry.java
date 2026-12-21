package com.mantodea.minecrpg.engine.characterdata;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

public final class CharacterDataRegistry {
    private static final Map<ResourceLocation, CharacterDataDefinition> DEFINITIONS = new LinkedHashMap<>();

    private CharacterDataRegistry() {}

    public static synchronized boolean register(CharacterDataDefinition definition) {
        if (definition == null)
            throw new IllegalArgumentException("character data definition is required");

        for (var modId : definition.requiredMods()) {
            if (!ModList.get().isLoaded(modId))
                return false;
        }

        if (DEFINITIONS.containsKey(definition.id()))
            throw new IllegalArgumentException("duplicate character data definition: " + definition.id());

        DEFINITIONS.put(definition.id(), definition);
        return true;
    }

    public static synchronized Optional<CharacterDataDefinition> get(ResourceLocation id) {
        if (id == null)
            return Optional.empty();

        return Optional.ofNullable(DEFINITIONS.get(id));
    }

    public static synchronized CharacterDataDefinition require(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("unknown character data: " + id));
    }

    public static synchronized Collection<CharacterDataDefinition> definitions() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }
}
