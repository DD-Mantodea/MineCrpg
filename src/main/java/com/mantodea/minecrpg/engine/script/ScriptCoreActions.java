package com.mantodea.minecrpg.engine.script;

import org.luaj.vm2.LuaValue;

import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnService;
import com.mantodea.minecrpg.engine.region.SpawnRequest;

import net.minecraft.resources.ResourceLocation;

public final class ScriptCoreActions {
    private ScriptCoreActions() {}

    public static void register() {
        ScriptActions.register("spawn_npc", (context, args) -> {
            if (context.level() == null)
                return LuaValue.FALSE;

            var template = ScriptHandle.from(args.arg(1), ScriptHandle.Kind.TEMPLATE);
            var ownerHandle = ScriptHandle.from(args.arg(2), ScriptHandle.Kind.ENTITY);

            if (template == null || ownerHandle == null) {
                com.mantodea.minecrpg.MineCrpg.LOGGER.warn(
                    "[ScriptAction] spawn_npc invalid template/owner action={} template={} owner={}",
                    args.arg(1),
                    args.arg(2)
                );
                return LuaValue.FALSE;
            }

            var owner = ownerId(ownerHandle.guid().toString());
            var service = RegionSpawnService.get(context.level());
            ScriptHandle spawnedHandle = null;

            for (var spawn : RegionSpawnRegistry.forDimension(context.level().dimension().location())) {
                if (!template.guid().equals(spawn.rootTemplateGuid()))
                    continue;

                var spawned = service.spawn(new SpawnRequest(spawn, owner, false)).orElse(null);

                if (spawned != null && spawnedHandle == null)
                    spawnedHandle = ScriptHandle.entity(spawned.entityId());
            }

            if (spawnedHandle == null)
                com.mantodea.minecrpg.MineCrpg.LOGGER.warn(
                    "[ScriptAction] spawn_npc no spawn definition for template {}",
                    template.guid()
                );

            return spawnedHandle == null ? LuaValue.NIL : spawnedHandle.toLua();
        });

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

    private static ResourceLocation ownerId(String value) {
        return value == null || value.isBlank()
            ? null
            : ResourceLocation.fromNamespaceAndPath("content", value);
    }
}
