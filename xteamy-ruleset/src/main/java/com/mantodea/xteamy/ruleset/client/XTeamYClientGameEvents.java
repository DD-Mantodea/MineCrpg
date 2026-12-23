package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.client.navigation.TurnMovementRules;
import com.mantodea.minecrpg.client.targeting.TargetMode;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import com.mantodea.xteamy.ruleset.client.ui.CharacterSheetUi;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = XTeamYRuleset.MODID, value = Dist.CLIENT)
public final class XTeamYClientGameEvents {
    private XTeamYClientGameEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (TargetMode.isActive() && !TurnMovementRules.isLocalPlayerTurn())
            TargetMode.cancel();

        CharacterSheetUi.onClientTick(event);
    }

}
