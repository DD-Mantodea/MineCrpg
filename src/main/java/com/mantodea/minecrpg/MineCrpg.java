package com.mantodea.minecrpg;

import org.slf4j.Logger;

import com.mantodea.minecrpg.animation.AnimationNetwork;
import com.mantodea.minecrpg.animation.AnimationService;
import com.mantodea.minecrpg.animation.AnimationType;
import com.mantodea.minecrpg.animation.PickupAnimationBackend;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import com.mantodea.minecrpg.engine.ai.NpcAiCommand;
import com.mantodea.minecrpg.engine.ai.NpcAiTestProfiles;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAiDriver;
import com.mantodea.minecrpg.engine.ai.combat.script.LuaAiScriptHost;
import com.mantodea.minecrpg.engine.ai.combat.script.LuaAiStateStore;
import com.mantodea.minecrpg.engine.attribute.AttributeRegistry;
import com.mantodea.minecrpg.engine.combat.CombatTurnService;
import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.content.ContentRuntime;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataSyncNetwork;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataSyncService;
import com.mantodea.minecrpg.inventory.InventoryLoginSync;
import com.mantodea.minecrpg.engine.combat.ServerDelayedTasks;
import com.mantodea.minecrpg.engine.attribute.AttributeModifiers;
import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;
import com.mantodea.minecrpg.engine.turn.TurnModeService;
import com.mantodea.minecrpg.inventory.server.ServerManagedInventoryStore;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import com.mantodea.minecrpg.engine.npc.NpcEntities;
import com.mantodea.minecrpg.engine.npc.NpcTypes;
import com.mantodea.minecrpg.engine.region.RegionRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnAttachments;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnService;
import com.mantodea.minecrpg.engine.region.RegionTestCommand;
import com.mantodea.minecrpg.engine.region.RegionTriggerAttachments;
import com.mantodea.minecrpg.engine.region.RegionTriggerRegistry;
import com.mantodea.minecrpg.engine.region.RegionTriggerService;
import com.mantodea.minecrpg.engine.script.ScriptEntityRegistry;
import com.mantodea.minecrpg.engine.script.ScriptCommand;
import com.mantodea.minecrpg.engine.script.ScriptCoreActions;
import com.mantodea.minecrpg.engine.script.ScriptHost;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.engine.script.ScriptStateStore;
import com.mantodea.minecrpg.engine.script.TriggerScripts;
import com.mantodea.minecrpg.engine.time.WorldTimeControl;
import com.mantodea.minecrpg.interaction.block.BlockInteractions;
import com.mantodea.minecrpg.inventory.network.ManagedInventoryNetwork;
import com.mantodea.minecrpg.rules.dice.DiceExpressionRegistry;
import com.mantodea.minecrpg.specialpath.SpecialNavigationRegistry;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

@Mod(MineCrpg.MODID)
public class MineCrpg {
    public static final String MODID = "minecrpg";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MineCrpg(IEventBus modEventBus, ModContainer modContainer) {
        AnimationService.register(AnimationType.PICKUP_ITEM, PickupAnimationBackend::play);

        BlockInteractions.register(modEventBus);

        SpecialNavigationRegistry.register(modEventBus);

        DiceExpressionRegistry.register(modEventBus);

        NpcEntities.register(modEventBus);
        NpcTypes.register(modEventBus);
        RegionTriggerAttachments.register(modEventBus);
        RegionSpawnAttachments.register(modEventBus);
        CombatTurnService.register();
        NpcAiTestProfiles.register();


        modEventBus.addListener(CharacterDataSyncNetwork::register);

        modEventBus.addListener(ManagedInventoryNetwork::register);

        modEventBus.addListener(ActionNetwork::register);
        modEventBus.addListener(AnimationNetwork::register);
        modEventBus.addListener(com.mantodea.minecrpg.network.ModToggleNetwork::register);

        modEventBus.addListener(AttributeRegistry::onRegister);
        modEventBus.addListener(AttributeRegistry::onModifyEntityAttributes);







        NeoForge.EVENT_BUS.addListener(InventoryLoginSync::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(CharacterDataSyncService::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(CharacterDataSyncService::onStartTracking);
        NeoForge.EVENT_BUS.addListener(CharacterDataSyncService::onPlayerClone);
        NeoForge.EVENT_BUS.addListener(CharacterDataSyncService::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(MineCrpg::onServerStarted);
        NeoForge.EVENT_BUS.addListener(MineCrpg::onServerStopping);
        NeoForge.EVENT_BUS.addListener(MineCrpg::onEntityLeaveLevel);

        NeoForge.EVENT_BUS.addListener(WorldTimeControl::onServerTick);

        NeoForge.EVENT_BUS.addListener(ServerDelayedTasks::onServerTick);
        NeoForge.EVENT_BUS.addListener(RegionTriggerService::onServerTick);
        NeoForge.EVENT_BUS.addListener(RegionTestCommand::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(ScriptCommand::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(NpcAiCommand::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(NpcCombatAiDriver::onServerTick);
        ScriptCoreActions.register();
        NeoForge.EVENT_BUS.addListener(ContentCatalog::onServerStarting);
        NeoForge.EVENT_BUS.addListener(ScriptHost::onServerStarting);
        NeoForge.EVENT_BUS.addListener(ScriptHost::onServerStopping);
        NeoForge.EVENT_BUS.addListener(LuaAiScriptHost::onServerStarting);
        NeoForge.EVENT_BUS.addListener(LuaAiScriptHost::onServerStopping);
        NeoForge.EVENT_BUS.addListener(ModRuntimeController::onServerTick);
    }

    private static void onEntityLeaveLevel(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof net.minecraft.server.level.ServerLevel))
            return;

        if (event.getEntity() instanceof NpcEntity npc) {
            ScriptEntityRegistry.unregister(npc.getUUID());
            ScriptStateStore.unregister(npc.getUUID());
        }
    }

    private static void onServerStarted(ServerStartedEvent event) {
        ContentRuntime.load(event.getServer());

        for (var level : event.getServer().getAllLevels())
            TriggerScripts.install(level);
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        AttributeModifiers.clearAll();
        DerivedStatAccess.clearAll();
        TurnModeService.clearAll();
        WorldTimeControl.clearAll();
        ServerManagedInventoryStore.clear();
        ServerDelayedTasks.clearAll();
        TriggerScripts.clear();
        RegionTriggerService.clearAll();
        RegionSpawnService.clearAll();
        RegionSpawnRegistry.clear();
        RegionTriggerRegistry.clear();
        RegionRegistry.clear();
        ContentCatalog.clear();
        ScriptEntityRegistry.clear();
        ScriptStateStore.clear();
        LuaAiStateStore.clearAll();
    }
}
