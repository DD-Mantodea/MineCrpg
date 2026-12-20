package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import com.mantodea.xteamy.ruleset.client.ui.ActionBarHud;
import com.mantodea.xteamy.ruleset.client.ui.CharacterSheetUi;
import com.mantodea.xteamy.ruleset.client.ui.CombatTurnOrderHud;
import com.mantodea.xteamy.ruleset.client.ui.PartySidebarHud;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = XTeamYRuleset.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XTeamYClientEvents {
    private XTeamYClientEvents() {}

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "party_sidebar"),
            PartySidebarHud.INSTANCE
        );
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "combat_turn_order"),
            CombatTurnOrderHud.INSTANCE
        );
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "combat_action_bar"),
            ActionBarHud.INSTANCE
        );
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "character_sheet"),
            CharacterSheetUi.INSTANCE
        );

        HudInteraction.register(PartySidebarHud.INSTANCE);
        HudInteraction.register(CombatTurnOrderHud.INSTANCE);
        HudInteraction.register(ActionBarHud.INSTANCE);
        HudInteraction.register(CharacterSheetUi.INSTANCE);
    }
}
