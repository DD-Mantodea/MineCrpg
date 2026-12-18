package com.mantodea.minecrpg.inventory.server;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mantodea.minecrpg.inventory.ManagedInventory;
import com.mantodea.minecrpg.inventory.network.ManagedInventoryNetwork;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class ServerManagedInventoryStore {
    private static final int CAPACITY = 36;

    private static final String PLAYER_DATA_KEY = "minecrpg_managed_inventory";

    private static final Map<UUID, ManagedInventory> INVENTORIES = new ConcurrentHashMap<>();

    private ServerManagedInventoryStore() {}

    public static ManagedInventory getOrCreate(ServerPlayer player) {
        return INVENTORIES.computeIfAbsent(player.getUUID(), id -> load(player));
    }

    public static void save(ServerPlayer player, ManagedInventory inventory) {
        player.getPersistentData().put(
            PLAYER_DATA_KEY,
            inventory.save(player.level().registryAccess())
        );
    }

    public static void saveAndSync(ServerPlayer player) {
        var inventory = getOrCreate(player);
        save(player, inventory);
        ManagedInventoryNetwork.sendSync(player, inventory);
    }

    public static void clear() {
        INVENTORIES.clear();
    }

    private static ManagedInventory load(ServerPlayer player) {
        var inventory = new ManagedInventory(player.getUUID(), CAPACITY);

        if (player.getPersistentData().contains(PLAYER_DATA_KEY, 10)) {
            CompoundTag tag = player.getPersistentData().getCompound(PLAYER_DATA_KEY);
            inventory.load(tag, player.level().registryAccess());
        }

        return inventory;
    }
}
