package com.mantodea.minecrpg.inventory;

import com.mantodea.minecrpg.inventory.network.ManagedInventoryNetwork;
import com.mantodea.minecrpg.inventory.server.ServerManagedInventoryStore;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class InventoryLoginSync {
    private InventoryLoginSync() {}

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;


        var inventory = ServerManagedInventoryStore.getOrCreate(player);
        ManagedInventoryNetwork.sendSync(player, inventory);
    }
}
