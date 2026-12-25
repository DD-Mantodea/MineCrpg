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
import com.mantodea.minecrpg.engine.region.TriggerDefinition;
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
        events.addListener(TriggerEvents.TriggerEntered.class, event -> dispatch(level, event, "on_trigger_enter"));
        events.addListener(TriggerEvents.TriggerLeft.class, event -> dispatch(level, event, "on_trigger_leave"));
    }

    public static void clear() {
        INSTALLED.clear();
    }

    private static void dispatch(ServerLevel level, TriggerEvents.TriggerEntered event, String hook) {
        var scriptGuid = scriptGuid(event.triggerId());

        if (scriptGuid == null) {
            com.mantodea.minecrpg.MineCrpg.LOGGER.warn("[TriggerScript] no script for trigger {}", event.triggerId());
            return;
        }

        var script = ScriptHost.getScript(scriptGuid);
        if (script == null) {
            com.mantodea.minecrpg.MineCrpg.LOGGER.warn(
                "[TriggerScript] missing script {} for trigger {}",
                scriptGuid, event.triggerId()
            );
            return;
        }
        if (!script.get(hook).isfunction())
            return;
        com.mantodea.minecrpg.MineCrpg.LOGGER.info("[TriggerScript] {} -> {} {}", event.triggerId(), scriptGuid, hook);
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

        if (scriptGuid == null) {
            com.mantodea.minecrpg.MineCrpg.LOGGER.warn("[TriggerScript] no script for trigger {}", event.triggerId());
            return;
        }

        var script = ScriptHost.getScript(scriptGuid);
        if (script == null) {
            com.mantodea.minecrpg.MineCrpg.LOGGER.warn(
                "[TriggerScript] missing script {} for trigger {}",
                scriptGuid, event.triggerId()
            );
            return;
        }
        if (!script.get(hook).isfunction())
            return;
        com.mantodea.minecrpg.MineCrpg.LOGGER.info("[TriggerScript] {} -> {} {}", event.triggerId(), scriptGuid, hook);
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

    private static UUID uuid(String value) {
        try {
            return value == null ? null : UUID.fromString(value);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static UUID scriptGuid(UUID triggerId) {
        var trigger = RegionTriggerRegistry.get(triggerId).orElse(null);

        if (trigger == null || trigger.rootTemplateGuid() == null)
            return null;

        return ContentCatalog.template(trigger.rootTemplateGuid())
            .map(RootTemplate::scriptGuid)
            .orElse(null);
    }

    private static LuaTable context(
        ServerLevel level,
        UUID triggerId,
        UUID regionId,
        String actorId,
        String eventName,
        UUID triggerEntityGuid,
        UUID rootTemplateGuid
    ) {
        var table = new LuaTable();
        table.set("event", eventName);
        table.set("self", triggerEntityGuid == null ? LuaValue.NIL : ScriptHandle.entity(triggerEntityGuid).toLua());
        table.set("trigger", triggerEntityGuid == null ? LuaValue.NIL : ScriptHandle.entity(triggerEntityGuid).toLua());
        table.set("actor", uuid(actorId) == null ? LuaValue.NIL : ScriptHandle.entity(uuid(actorId)).toLua());
        table.set("root_template", rootTemplateGuid == null ? LuaValue.NIL : ScriptHandle.template(rootTemplateGuid).toLua());
        table.set("region", regionId.toString());
        table.set("dimension", level.dimension().location().toString());
        table.set("state", RuleScriptBridge.stateTable(
            triggerEntityGuid == null ? null : triggerEntityGuid.toString()
        ));
        ScriptContexts.installLookup(table);
        ScriptContexts.installActions(table, new ScriptActionContext(
            level,
            triggerEntityGuid,
            uuid(actorId),
            eventName
        ));

        table.set("spawn_region", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var ownerHandle = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);
                var ownerGuid = ownerHandle == null ? triggerEntityGuid : ownerHandle.guid();
                var trigger = triggerByEntityGuid(ownerGuid);

                if (ownerGuid == null || trigger == null)
                    return LuaValue.valueOf(0);

                var service = RegionSpawnService.get(level);
                var count = 0;

                for (var spawn : RegionSpawnRegistry.forDimension(trigger.dimension())) {
                    if (spawn.regionId().equals(trigger.regionId())
                        && service.spawn(new SpawnRequest(spawn, ownerId(ownerGuid), false)).isPresent()) {
                        count++;
                    }
                }

                return LuaValue.valueOf(count);
            }
        });

        table.set("clear_owned", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var ownerHandle = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);
                var ownerGuid = ownerHandle == null ? triggerEntityGuid : ownerHandle.guid();

                if (ownerGuid == null)
                    return LuaValue.FALSE;

                return LuaValue.valueOf(RegionSpawnService.get(level).despawnByOwner(ownerId(ownerGuid)));
            }
        });

        return table;
    }

    private static TriggerDefinition triggerByEntityGuid(UUID entityGuid) {
        if (entityGuid == null)
            return null;

        for (var trigger : RegionTriggerRegistry.all()) {
            if (entityGuid.equals(trigger.entityGuid()))
                return trigger;
        }

        return null;
    }

    private static UUID ownerId(UUID entityGuid) {
        return entityGuid;
    }
}
