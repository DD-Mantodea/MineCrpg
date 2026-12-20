package com.mantodea.xteamy.ruleset.client;

import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import com.mantodea.xteamy.ruleset.client.ui.CharacterSheetUi;
import com.mantodea.xteamy.ruleset.client.ui.PartySidebarCommands;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = XTeamYRuleset.MODID, value = Dist.CLIENT)
public final class XTeamYClientGameEvents {
    private XTeamYClientGameEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        CharacterSheetUi.onClientTick(event);
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        PartySidebarCommands.register(event);
    }
}
