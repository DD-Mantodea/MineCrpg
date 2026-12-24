package com.mantodea.minecrpg.engine.script;

import java.util.HashMap;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;

public final class ScriptEntityRegistry {
    private static final HashMap<UUID, UUID> ROOT_TEMPLATES = new HashMap<>();
    private static final HashMap<UUID, ServerLevel> LEVELS = new HashMap<>();

    private ScriptEntityRegistry() {}

    public static void register(UUID entityGuid, UUID rootTemplateGuid) {
        register(entityGuid, rootTemplateGuid, null);
    }

    public static void register(UUID entityGuid, UUID rootTemplateGuid, ServerLevel level) {
        if (entityGuid == null)
            return;

        if (rootTemplateGuid == null)
            ROOT_TEMPLATES.remove(entityGuid);
        else
            ROOT_TEMPLATES.put(entityGuid, rootTemplateGuid);

        if (level == null)
            LEVELS.remove(entityGuid);
        else
            LEVELS.put(entityGuid, level);
    }

    public static ServerLevel level(UUID entityGuid) {
        return entityGuid == null ? null : LEVELS.get(entityGuid);
    }

    public static UUID rootTemplate(UUID entityGuid) {
        return entityGuid == null ? null : ROOT_TEMPLATES.get(entityGuid);
    }

    public static void unregister(UUID entityGuid) {
        if (entityGuid != null) {
            ROOT_TEMPLATES.remove(entityGuid);
            LEVELS.remove(entityGuid);
        }
    }

    public static void clear() {
        ROOT_TEMPLATES.clear();
        LEVELS.clear();
    }
}
