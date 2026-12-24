package com.mantodea.minecrpg.engine.script;

import java.util.HashMap;
import java.util.UUID;

public final class ScriptEntityRegistry {
    private static final HashMap<UUID, UUID> ROOT_TEMPLATES = new HashMap<>();

    private ScriptEntityRegistry() {}

    public static void register(UUID entityGuid, UUID rootTemplateGuid) {
        if (entityGuid == null)
            return;

        if (rootTemplateGuid == null)
            ROOT_TEMPLATES.remove(entityGuid);
        else
            ROOT_TEMPLATES.put(entityGuid, rootTemplateGuid);
    }

    public static UUID rootTemplate(UUID entityGuid) {
        return entityGuid == null ? null : ROOT_TEMPLATES.get(entityGuid);
    }

    public static void unregister(UUID entityGuid) {
        if (entityGuid != null)
            ROOT_TEMPLATES.remove(entityGuid);
    }

    public static void clear() {
        ROOT_TEMPLATES.clear();
    }
}
