package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.animation.ClientAnimationDispatcher;
import com.mantodea.minecrpg.client.debug.ClientDebugConfig;
import com.mantodea.minecrpg.client.debug.ImGuiClient;
import com.mantodea.minecrpg.client.render.NpcEntityRenderer;
import com.mantodea.minecrpg.client.ui.character.PlayerPreviewElement;
import com.mantodea.minecrpg.client.ui.hud.HudHoverOverlay;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.minecrpg.client.ui.hud.HudLayerGroup;
import com.mantodea.minecrpg.client.ui.hud.HudLayerOrder;
import com.mantodea.minecrpg.client.ui.hud.HudLayerRegistry;
import com.mantodea.minecrpg.client.ui.hud.WorldContextMenuHud;
import com.mantodea.minecrpg.client.input.PartySidebarInputHandler;
import com.mantodea.minecrpg.engine.npc.NpcEntities;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = MineCrpg.MODID, dist = Dist.CLIENT)
public final class MineCrpgClient {
    private static ClientRuntime runtime;

    public MineCrpgClient(ModContainer container, IEventBus modEventBus) {
        ClientDebugConfig.load();
        runtime = new ClientRuntime();

        modEventBus.addListener(MineCrpgClient::registerRenderers);

        HudLayerRegistry.register(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "world_context_menu"),
            WorldContextMenuHud.INSTANCE,
            HudLayerOrder.OVERLAY
        );
        HudLayerRegistry.register(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "hud_hover_hint"),
            HudHoverOverlay.INSTANCE,
            HudLayerOrder.HOVER
        );

        modEventBus.addListener(MineCrpgClient::registerGuiLayers);


        NeoForge.EVENT_BUS.addListener(ClientAnimationDispatcher::onClientTick);
        NeoForge.EVENT_BUS.addListener(ImGuiClient::onRenderGui);
        NeoForge.EVENT_BUS.addListener(ImGuiClient::onMouseButton);
        NeoForge.EVENT_BUS.addListener(ImGuiClient::onMouseScroll);
        NeoForge.EVENT_BUS.addListener(ImGuiClient::onInteractionKey);

        NeoForge.EVENT_BUS.addListener(PlayerPreviewElement::onRenderNameTag);

        NeoForge.EVENT_BUS.addListener(PlayerPreviewElement::onClientTick);

        new PartySidebarInputHandler();
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NpcEntities.NPC.get(), NpcEntityRenderer::new);
    }


    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(
            VanillaGuiLayers.CHAT,
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "hud_layers"),
            HudLayerGroup.INSTANCE
        );
    }
    
    public static ClientRuntime getRuntime() {
        if (runtime == null)
            throw new IllegalStateException("Client runtime has not been initialized");

        return runtime;
    }
}
