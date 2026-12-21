package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.client.action.ClientActionRouter;
import com.mantodea.minecrpg.client.ui.hud.HudLayerOrder;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mantodea.minecrpg.engine.turn.TurnClientStateStore;
import com.mantodea.minecrpg.client.ui.hud.HudLayerRegistry;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import com.mantodea.xteamy.ruleset.client.ui.ActionBarHud;
import com.mantodea.xteamy.ruleset.client.ui.CharacterSheetUi;
import com.mantodea.xteamy.ruleset.client.ui.CombatTurnOrderHud;
import com.mantodea.xteamy.ruleset.client.ui.PartySidebarHud;

import com.mantodea.xteamy.ruleset.rules.combat.CombatPathPayload;
import com.mantodea.xteamy.ruleset.rules.combat.NpcAttackController;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;


public final class XTeamYClientEvents {
    private XTeamYClientEvents() {}

    public static void registerHudLayers() {
        TurnClientStateStore.register(new XTeamYTurnClientState());
        var npcAttackController = new NpcAttackController(MineCrpgClient.getRuntime().getPathfindingHandler());
        NeoForge.EVENT_BUS.addListener(npcAttackController::onClientTick);
        ClientActionRouter.register(new XTeamYClientActionHandler());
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
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            CombatPathPayload.TYPE,
            CombatPathPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> NpcAttackController.acceptServerPath(payload))
        );
    }
}
