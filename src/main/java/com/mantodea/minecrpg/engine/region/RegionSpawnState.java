package com.mantodea.minecrpg.engine.region;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;

public final class RegionSpawnState implements INBTSerializable<CompoundTag> {
    private final HashMap<UUID, SpawnedEntity> entries = new HashMap<>();

    public void put(SpawnedEntity spawned) {
        entries.put(spawned.entityId(), spawned);
    }

    public void remove(UUID entityId) {
        entries.remove(entityId);
    }

    public List<SpawnedEntity> all() {
        return List.copyOf(entries.values());
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        var tag = new CompoundTag();
        var list = new ListTag();

        for (var entry : entries.values()) {
            var item = new CompoundTag();
            item.putUUID("entity", entry.entityId());
            item.putString("spawn", entry.spawnId().toString());
            item.putString("region", entry.regionId().toString());
            item.putString("owner", entry.ownerId().toString());
            item.putBoolean("persistent", entry.persistent());
            list.add(item);
        }

        tag.put("spawned", list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        entries.clear();

        var list = tag.getList("spawned", Tag.TAG_COMPOUND);
        for (var i = 0; i < list.size(); i++) {
            var item = list.getCompound(i);
            var entityId = item.hasUUID("entity") ? item.getUUID("entity") : null;
            var spawnId = parseId(item.getString("spawn"));
            var regionId = parseId(item.getString("region"));
            var ownerId = parseId(item.getString("owner"));

            if (entityId != null && spawnId != null && regionId != null && ownerId != null)
                entries.put(entityId, new SpawnedEntity(
                    entityId,
                    spawnId,
                    regionId,
                    ownerId,
                    item.getBoolean("persistent")
                ));
        }
    }

    private static UUID parseId(String value) {
        if (value == null || value.isBlank())
            return null;
        if (value.startsWith("content:"))
            value = value.substring("content:".length());
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
