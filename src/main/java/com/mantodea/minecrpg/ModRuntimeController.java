package com.mantodea.minecrpg;

import com.mantodea.minecrpg.engine.combat.ServerDelayedTasks;
import com.mantodea.minecrpg.engine.content.ContentRuntime;
import com.mantodea.minecrpg.engine.region.RegionRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnService;
import com.mantodea.minecrpg.engine.region.RegionTriggerRegistry;
import com.mantodea.minecrpg.engine.region.RegionTriggerService;
import com.mantodea.minecrpg.engine.script.TriggerScripts;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Applies the global ModState transition on the server thread:
 * disable -> remove all MineCrpg runtime content and despawn owned NPCs;
 * enable  -> reload ContentCatalog placements and trigger services.
 */
public final class ModRuntimeController {
    private static boolean lastEnabled = true;

    private ModRuntimeController() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        var enabled = ModState.isEnabled();

        if (enabled == lastEnabled)
            return;

        lastEnabled = enabled;

        if (!enabled) {
            for (var level : event.getServer().getAllLevels()) {
                var service = RegionSpawnService.get(level);
                for (var spawned : service.ownership().all())
                    service.despawn(spawned.entityId());
            }

            TriggerScripts.clear();
            RegionTriggerService.clearAll();
            RegionSpawnService.clearAll();
            RegionSpawnRegistry.clear();
            RegionTriggerRegistry.clear();
            RegionRegistry.clear();
            ServerDelayedTasks.clearAll();
            MineCrpg.LOGGER.info("[MineCrpg] Disabled: vanilla mode restored");
            return;
        }

        ContentRuntime.load(event.getServer());

        for (var level : event.getServer().getAllLevels())
            TriggerScripts.install(level);

        MineCrpg.LOGGER.info("[MineCrpg] Enabled: content reloaded");
    }
}
