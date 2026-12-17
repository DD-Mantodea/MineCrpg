package com.mantodea.minecrpg.engine.character;

import com.mantodea.minecrpg.inventory.ManagedInventoryNetwork;
import com.mantodea.minecrpg.inventory.ServerManagedInventoryStore;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class CharacterSync {
    private CharacterSync() {}

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;

        CharacterService.ensureFixed(player);
        CharacterNetwork.sendSync(player);

        var inventory = ServerManagedInventoryStore.getOrCreate(player);
        ManagedInventoryNetwork.sendSync(player, inventory);
    }
}
