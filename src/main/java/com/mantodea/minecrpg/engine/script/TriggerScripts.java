package com.mantodea.minecrpg.engine.script;

import java.util.HashSet;
import java.util.UUID;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.content.RootTemplate;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnService;
import com.mantodea.minecrpg.engine.region.RegionTriggerRegistry;
import com.mantodea.minecrpg.engine.region.RegionTriggerService;
import com.mantodea.minecrpg.engine.region.SpawnRequest;
import com.mantodea.minecrpg.engine.region.TriggerEvents;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class TriggerScripts {
    private static final HashSet<ResourceKey<Level>> INSTALLED = new HashSet<>();

    private TriggerScripts() {}

    public static void install(ServerLevel level) {
        if (!INSTALLED.add(level.dimension()))
            return;

        var events = RegionTriggerService.get(level).events();
        events.addListener(TriggerEvents.TriggerEntered.class, event -> dispatch(level, event, "on_enter"));
        events.addListener(TriggerEvents.TriggerLeft.class, event -> dispatch(level, event, "on_leave"));
    }

    public static void clear() {
        INSTALLED.clear();
    }

    private static void dispatch(ServerLevel level, TriggerEvents.TriggerEntered event, String hook) {
        var scriptGuid = scriptGuid(event.triggerId());

        if (scriptGuid != null)
            ScriptHost.call(scriptGuid, hook, context(
                level,
                event.triggerId(),
                event.regionId(),
                event.entityId().toString(),
                "enter",
                event.triggerEntityGuid(),
                event.rootTemplateGuid()
            ));
    }

    private static void dispatch(ServerLevel level, TriggerEvents.TriggerLeft event, String hook) {
        var scriptGuid = scriptGuid(event.triggerId());

        if (scriptGuid != null)
            ScriptHost.call(scriptGuid, hook, context(
                level,
                event.triggerId(),
                event.regionId(),
                event.entityId().toString(),
                "leave",
                event.triggerEntityGuid(),
                event.rootTemplateGuid()
            ));
    }

    private static UUID scriptGuid(ResourceLocation triggerId) {
        var trigger = RegionTriggerRegistry.get(triggerId).orElse(null);

        if (trigger == null || trigger.rootTemplateGuid() == null)
            return null;

        return ContentCatalog.template(trigger.rootTemplateGuid())
            .map(RootTemplate::scriptGuid)
            .orElse(null);
    }

    private static LuaTable context(
        ServerLevel level,
        ResourceLocation triggerId,
        ResourceLocation regionId,
        String actorId,
        String eventName,
        UUID triggerEntityGuid,
        UUID rootTemplateGuid
    ) {
        var table = new LuaTable();
        table.set("event", eventName);
        table.set("trigger", triggerId.toString());
        table.set("region", regionId.toString());
        table.set("actor", actorId);
        table.set("dimension", level.dimension().location().toString());
        table.set("trigger_entity_guid", triggerEntityGuid == null ? "" : triggerEntityGuid.toString());
        table.set("root_template_guid", rootTemplateGuid == null ? "" : rootTemplateGuid.toString());

        table.set("spawn", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var spawnId = ResourceLocation.tryParse(args.arg(1).optjstring(""));
                var ownerId = ResourceLocation.tryParse(args.arg(2).optjstring(triggerId.toString()));

                if (spawnId == null || ownerId == null)
                    return LuaValue.FALSE;

                var spawn = RegionSpawnRegistry.get(spawnId).orElse(null);
                if (spawn == null)
                    return LuaValue.FALSE;

                return LuaValue.valueOf(
                    RegionSpawnService.get(level).spawn(new SpawnRequest(spawn, ownerId, false)).isPresent()
                );
            }
        });

        table.set("spawn_region", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var ownerId = ResourceLocation.tryParse(args.arg(1).optjstring(triggerId.toString()));
                var trigger = RegionTriggerRegistry.get(triggerId).orElse(null);

                if (ownerId == null || trigger == null)
                    return LuaValue.valueOf(0);

                var service = RegionSpawnService.get(level);
                var count = 0;

                for (var spawn : RegionSpawnRegistry.forDimension(trigger.dimension())) {
                    if (spawn.regionId().equals(trigger.regionId())
                        && service.spawn(new SpawnRequest(spawn, ownerId, false)).isPresent()) {
                        count++;
                    }
                }

                return LuaValue.valueOf(count);
            }
        });

        table.set("clear_owned", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var ownerId = ResourceLocation.tryParse(args.arg(1).optjstring(triggerId.toString()));

                if (ownerId == null)
                    return LuaValue.FALSE;

                return LuaValue.valueOf(RegionSpawnService.get(level).despawnByOwner(ownerId));
            }
        });

        return table;
    }
}
