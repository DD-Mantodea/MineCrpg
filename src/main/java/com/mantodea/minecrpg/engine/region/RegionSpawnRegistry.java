package com.mantodea.minecrpg.engine.region;

import java.util.ArrayList;
import java.util.Objects;

import java.util.HashMap;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class RegionSpawnRegistry {
    private static final HashMap<ResourceLocation, SpawnDefinition> SPAWNS = new HashMap<>();

    private RegionSpawnRegistry() {}

    public static void register(SpawnDefinition spawn) {
        Objects.requireNonNull(spawn, "spawn cannot be null");

        if (SPAWNS.containsKey(spawn.id()))
            throw new IllegalArgumentException("Spawn already exists: " + spawn.id());

        var region = RegionRegistry.get(spawn.regionId()).orElse(null);

        if (region == null)
            throw new IllegalArgumentException("Unknown spawn region: " + spawn.regionId());

        if (!region.dimension().equals(spawn.dimension()))
            throw new IllegalArgumentException("Spawn and region must be in the same dimension: " + spawn.id());

        if (!region.contains(spawn.position().x, spawn.position().y, spawn.position().z))
            throw new IllegalArgumentException("Spawn must be inside its region: " + spawn.id());

        SPAWNS.put(spawn.id(), spawn);
    }

    public static Optional<SpawnDefinition> get(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");
        return Optional.ofNullable(SPAWNS.get(id));
    }

    public static ArrayList<SpawnDefinition> forDimension(ResourceLocation dimension) {
        Objects.requireNonNull(dimension, "dimension cannot be null");

        var result = new ArrayList<SpawnDefinition>();
        for (var spawn : SPAWNS.values()) {
            if (spawn.dimension().equals(dimension))
                result.add(spawn);
        }
        return result;
    }

    public static ArrayList<SpawnDefinition> all() {
        return new ArrayList<>(SPAWNS.values());
    }

    public static void clear() {
        SPAWNS.clear();
    }
}
