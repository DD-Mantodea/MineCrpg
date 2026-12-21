package com.mantodea.minecrpg.engine.characterdata;

import com.mantodea.minecrpg.MineCrpg;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = MineCrpg.MODID, value = Dist.CLIENT)
public final class CharacterDataSyncClientEvents {
    private CharacterDataSyncClientEvents() {}

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        CharacterDataSyncStore.clear();
    }
}
