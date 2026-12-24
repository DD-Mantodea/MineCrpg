package com.mantodea.minecrpg.engine.region;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;

public final class SpawnOwnership {
    private final LinkedHashMap<UUID, SpawnedEntity> entries = new LinkedHashMap<>();

    public void track(SpawnedEntity spawned) {
        Objects.requireNonNull(spawned, "spawned cannot be null");
        entries.put(spawned.entityId(), spawned);
    }

    public Optional<SpawnedEntity> get(UUID entityId) {
        return Optional.ofNullable(entries.get(entityId));
    }

    public Optional<SpawnedEntity> remove(UUID entityId) {
        return Optional.ofNullable(entries.remove(entityId));
    }

    public List<SpawnedEntity> all() {
        return List.copyOf(entries.values());
    }

    public List<SpawnedEntity> bySpawn(ResourceLocation spawnId) {
        Objects.requireNonNull(spawnId, "spawnId cannot be null");
        return filter(entry -> entry.spawnId().equals(spawnId));
    }

    public List<SpawnedEntity> byRegion(ResourceLocation regionId) {
        Objects.requireNonNull(regionId, "regionId cannot be null");
        return filter(entry -> entry.regionId().equals(regionId));
    }

    public List<SpawnedEntity> byOwner(ResourceLocation ownerId) {
        Objects.requireNonNull(ownerId, "ownerId cannot be null");
        return filter(entry -> entry.ownerId().equals(ownerId));
    }

    private List<SpawnedEntity> filter(java.util.function.Predicate<SpawnedEntity> predicate) {
        var result = new ArrayList<SpawnedEntity>();
        for (var entry : entries.values()) {
            if (predicate.test(entry))
                result.add(entry);
        }
        return result;
    }
}
