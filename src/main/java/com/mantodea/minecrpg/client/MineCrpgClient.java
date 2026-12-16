package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.render.NpcEntityRenderer;
import com.mantodea.minecrpg.client.ui.PartySidebarCommands;
import com.mantodea.minecrpg.client.ui.PartySidebarHud;
import com.mantodea.minecrpg.engine.npc.NpcEntities;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = MineCrpg.MODID, dist = Dist.CLIENT)
public final class MineCrpgClient {
    private static ClientRuntime runtime;

    public MineCrpgClient(ModContainer container, IEventBus modEventBus) {
        runtime = new ClientRuntime();

        modEventBus.addListener(MineCrpgClient::registerRenderers);

        modEventBus.addListener(MineCrpgClient::registerGuiLayers);

        NeoForge.EVENT_BUS.addListener(PartySidebarCommands::register);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NpcEntities.NPC.get(), NpcEntityRenderer::new);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(MineCrpg.MODID, "party_sidebar"),
            PartySidebarHud.INSTANCE
        );
    }
    
    public static ClientRuntime getRuntime() {
        if (runtime == null)
            throw new IllegalStateException("Client runtime has not been initialized");

        return runtime;
    }
}
