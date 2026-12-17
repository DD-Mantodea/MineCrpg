package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.render.NpcEntityRenderer;
import com.mantodea.minecrpg.client.ui.character.CharacterSheetUi;
import com.mantodea.minecrpg.client.ui.character.PlayerPreviewElement;
import com.mantodea.minecrpg.client.ui.combat.CombatTurnOrderHud;
import com.mantodea.minecrpg.client.ui.inventory.CharacterItemSlot;
import com.mantodea.minecrpg.client.ui.inventory.ManagedInventoryElement;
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

@Mod(value = MineCrpg.MODID, dist = Dist.CLIENT)
public final class MineCrpgClient {
    private static ClientRuntime runtime;

    public MineCrpgClient(ModContainer container, IEventBus modEventBus) {
        runtime = new ClientRuntime();

        CharacterItemSlot.register();

        ManagedInventoryElement.register();

        PlayerPreviewElement.register();

        modEventBus.addListener(MineCrpgClient::registerRenderers);

        modEventBus.addListener(MineCrpgClient::registerGuiLayers);

        NeoForge.EVENT_BUS.addListener(PartySidebarCommands::register);

        NeoForge.EVENT_BUS.addListener(CharacterSheetUi::onClientTick);

        NeoForge.EVENT_BUS.addListener(PlayerPreviewElement::onRenderNameTag);

        new PartySidebarInputHandler();
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NpcEntities.NPC.get(), NpcEntityRenderer::new);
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
    }
    
    public static ClientRuntime getRuntime() {
        if (runtime == null)
            throw new IllegalStateException("Client runtime has not been initialized");

        return runtime;
    }
}
