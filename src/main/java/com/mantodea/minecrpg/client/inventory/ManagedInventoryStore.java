package com.mantodea.minecrpg.client.inventory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mantodea.minecrpg.inventory.ManagedInventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public final class ManagedInventoryStore {
    private static final int DEFAULT_CAPACITY = 36;

    private static final Map<UUID, ManagedInventory> INVENTORIES = new ConcurrentHashMap<>();

    private ManagedInventoryStore() {}

    public static ManagedInventory getOrCreate(UUID ownerId) {
        return INVENTORIES.computeIfAbsent(
            ownerId,
            id -> new ManagedInventory(id, DEFAULT_CAPACITY)
        );
    }

    public static ManagedInventory get(UUID ownerId) {
        return INVENTORIES.get(ownerId);
    }

    public static void updateFromTag(UUID ownerId, CompoundTag tag, HolderLookup.Provider registries) {
        getOrCreate(ownerId).load(tag, registries);
    }

    public static void clear() {
        INVENTORIES.clear();
    }
}
