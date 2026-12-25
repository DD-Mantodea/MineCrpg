package com.mantodea.minecrpg.engine.script;

import java.util.UUID;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnService;
import com.mantodea.minecrpg.engine.region.SpawnRequest;

public final class ScriptCoreActions {
    private ScriptCoreActions() {}

    public static void register() {
        ScriptActions.register("spawn_npc", (context, args) -> {
            var spawned = spawnOne(context, args);

            if (spawned != null)
                return spawned.toLua();

            return LuaValue.NIL;
        });

        ScriptActions.register("spawn_npc_all", (context, args) -> spawnAll(context, args));

        ScriptActions.register("despawn_owned", (context, args) -> {
            if (context.level() == null)
                return LuaValue.FALSE;

            var ownerHandle = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);

            if (ownerHandle == null)
                return LuaValue.FALSE;

            return LuaValue.valueOf(RegionSpawnService.get(context.level()).despawnByOwner(
                ownerId(ownerHandle.guid().toString())
            ));
        });

        ScriptActions.register("despawn_entity", (context, args) -> {
            if (context.level() == null)
                return LuaValue.FALSE;

            var entity = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.ENTITY);

            if (entity == null)
                return LuaValue.FALSE;

            return LuaValue.valueOf(RegionSpawnService.get(context.level()).despawn(entity.guid()));
        });
    }

    private static ScriptHandle spawnOne(ScriptActionContext context, org.luaj.vm2.Varargs args) {
        if (context.level() == null)
            return null;

        var template = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.TEMPLATE);
        var ownerHandle = ScriptHandle.from(args.arg(2), ScriptHandle.Kind.ENTITY);

        if (template == null || ownerHandle == null) {
            MineCrpg.LOGGER.warn(
                "[ScriptAction] spawn_npc invalid template/owner action={} template={} owner={}",
                args.arg(1),
                args.arg(2)
            );
            return null;
        }

        var owner = ownerId(ownerHandle.guid().toString());
        var service = RegionSpawnService.get(context.level());

        for (var spawn : RegionSpawnRegistry.forDimension(context.level().dimension().location())) {
            if (!template.guid().equals(spawn.rootTemplateGuid()))
                continue;

            var spawned = service.spawn(new SpawnRequest(spawn, owner, false)).orElse(null);

            if (spawned != null)
                return ScriptHandle.entity(spawned.entityId());
        }

        MineCrpg.LOGGER.warn("[ScriptAction] spawn_npc no spawn definition for template {}", template.guid());
        return null;
    }

    private static LuaTable spawnAll(ScriptActionContext context, org.luaj.vm2.Varargs args) {
        var result = new LuaTable();

        if (context.level() == null)
            return result;

        var template = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.TEMPLATE);
        var ownerHandle = ScriptHandle.from(args.arg(2), ScriptHandle.Kind.ENTITY);

        if (template == null || ownerHandle == null)
            return result;

        var owner = ownerId(ownerHandle.guid().toString());
        var service = RegionSpawnService.get(context.level());
        var index = 1;

        for (var spawn : RegionSpawnRegistry.forDimension(context.level().dimension().location())) {
            if (!template.guid().equals(spawn.rootTemplateGuid()))
                continue;

            var spawned = service.spawn(new SpawnRequest(spawn, owner, false)).orElse(null);

            if (spawned != null)
                result.set(index++, ScriptHandle.entity(spawned.entityId()).toLua());
        }

        return result;
    }

    private static UUID ownerId(String value) {
        if (value == null || value.isBlank())
            return null;
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
