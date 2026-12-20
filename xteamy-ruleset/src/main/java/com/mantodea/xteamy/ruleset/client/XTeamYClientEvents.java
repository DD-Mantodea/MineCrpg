package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.minecrpg.client.ui.hud.HudLayerOrder;
import com.mantodea.minecrpg.client.ui.hud.HudLayerRegistry;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import com.mantodea.xteamy.ruleset.client.ui.ActionBarHud;
import com.mantodea.xteamy.ruleset.client.ui.CharacterSheetUi;
import com.mantodea.xteamy.ruleset.client.ui.CombatTurnOrderHud;
import com.mantodea.xteamy.ruleset.client.ui.PartySidebarHud;

import net.minecraft.resources.ResourceLocation;


public final class XTeamYClientEvents {
    private XTeamYClientEvents() {}

    public static void registerHudLayers() {
        HudLayerRegistry.register(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "party_sidebar"),
            PartySidebarHud.INSTANCE,
            HudLayerOrder.CONTENT
        );
        HudLayerRegistry.register(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "combat_turn_order"),
            CombatTurnOrderHud.INSTANCE,
            HudLayerOrder.CONTENT
        );
        HudLayerRegistry.register(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "combat_action_bar"),
            ActionBarHud.INSTANCE,
            HudLayerOrder.CONTENT
        );
        HudLayerRegistry.register(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "character_sheet"),
            CharacterSheetUi.INSTANCE,
            HudLayerOrder.CONTENT
        );

        HudInteraction.register(PartySidebarHud.INSTANCE);
        HudInteraction.register(CombatTurnOrderHud.INSTANCE);
        HudInteraction.register(ActionBarHud.INSTANCE);
        HudInteraction.register(CharacterSheetUi.INSTANCE);
    }
}
