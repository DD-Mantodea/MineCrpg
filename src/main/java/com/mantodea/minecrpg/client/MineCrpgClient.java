package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.animation.AnimationTickHud;
import com.mantodea.minecrpg.client.animation.ClientAnimationDispatcher;
import com.mantodea.minecrpg.client.navigation.NpcAttackController;
import com.mantodea.minecrpg.client.render.NpcEntityRenderer;
import com.mantodea.minecrpg.animation.EntityAnimationPayload;
import com.mantodea.minecrpg.client.ui.character.CharacterSheetUi;
import com.mantodea.minecrpg.client.ui.hud.HudHoverOverlay;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.minecrpg.client.ui.character.PlayerPreviewElement;
import com.mantodea.minecrpg.client.ui.combat.ActionBarHud;
import com.mantodea.minecrpg.client.ui.combat.CombatTurnOrderHud;
import com.mantodea.minecrpg.client.ui.party.PartySidebarCommands;
import com.mantodea.minecrpg.client.ui.party.PartySidebarHud;
import com.mantodea.minecrpg.client.input.PartySidebarInputHandler;
import com.mantodea.minecrpg.engine.npc.NpcEntities;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.mantodea.minecrpg.engine.combat.CombatPathPayload;

@Mod(value = MineCrpg.MODID, dist = Dist.CLIENT)
public final class MineCrpgClient {
    private static ClientRuntime runtime;

    public MineCrpgClient(ModContainer container, IEventBus modEventBus) {
        runtime = new ClientRuntime();

        modEventBus.addListener(MineCrpgClient::registerRenderers);

        modEventBus.addListener(MineCrpgClient::registerGuiLayers);

        modEventBus.addListener(MineCrpgClient::registerPayloadHandlers);

        NeoForge.EVENT_BUS.addListener(ClientAnimationDispatcher::onClientTick);

        NeoForge.EVENT_BUS.addListener(PartySidebarCommands::register);

        NeoForge.EVENT_BUS.addListener(CharacterSheetUi::onClientTick);

        NeoForge.EVENT_BUS.addListener(PlayerPreviewElement::onRenderNameTag);

        NeoForge.EVENT_BUS.addListener(PlayerPreviewElement::onClientTick);

        new PartySidebarInputHandler();

        HudInteraction.register(PartySidebarHud.INSTANCE);
        HudInteraction.register(CombatTurnOrderHud.INSTANCE);
        HudInteraction.register(ActionBarHud.INSTANCE);
        HudInteraction.register(CharacterSheetUi.INSTANCE);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NpcEntities.NPC.get(), NpcEntityRenderer::new);
    }

    private static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            CombatPathPayload.TYPE,
            CombatPathPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> NpcAttackController.acceptServerPath(payload))
        );
        event.registrar("1").playToClient(
            EntityAnimationPayload.TYPE,
            EntityAnimationPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> ClientAnimationDispatcher.handle(payload))
        );
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "party_sidebar"),
            PartySidebarHud.INSTANCE
        );

        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "combat_turn_order"),
            CombatTurnOrderHud.INSTANCE
        );

        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "combat_action_bar"),
            ActionBarHud.INSTANCE
        );

        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "character_sheet"),
            CharacterSheetUi.INSTANCE
        );

        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "animation_tick_debug"),
            AnimationTickHud.INSTANCE
        );

        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "hud_hover_hint"),
            HudHoverOverlay.INSTANCE
        );
    }
    
    public static ClientRuntime getRuntime() {
        if (runtime == null)
            throw new IllegalStateException("Client runtime has not been initialized");

        return runtime;
    }
}
