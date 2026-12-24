package com.mantodea.minecrpg.engine.ai.combat;

import java.util.HashMap;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;

public final class NpcCombatAiRegistry {
    private static final HashMap<ResourceLocation, NpcCombatProfile> PROFILES = new HashMap<>();
    private static final HashMap<UUID, NpcCombatProfile> GUID_PROFILES = new HashMap<>();

    private NpcCombatAiRegistry() {}

    public static void register(UUID scriptGuid, NpcCombatProfile profile) {
        if (scriptGuid == null || profile == null)
            throw new IllegalArgumentException("Combat AI GUID profile cannot be null");

        var previous = GUID_PROFILES.putIfAbsent(scriptGuid, profile);

        if (previous != null)
            throw new IllegalArgumentException("Combat AI script already exists: " + scriptGuid);
    }

    public static NpcCombatProfile get(UUID scriptGuid) {
        return scriptGuid == null ? null : GUID_PROFILES.get(scriptGuid);
    }

    public static void unregister(UUID scriptGuid) {
        if (scriptGuid != null)
            GUID_PROFILES.remove(scriptGuid);
    }

    public static void register(NpcCombatProfile profile) {
        if (profile == null)
            throw new IllegalArgumentException("Combat AI profile cannot be null");

        var previous = PROFILES.putIfAbsent(profile.id(), profile);

        if (previous != null)
            throw new IllegalArgumentException("Combat AI profile already exists: " + profile.id());
    }

    public static NpcCombatProfile get(ResourceLocation id) {
        return id == null ? null : PROFILES.get(id);
    }

    public static void unregister(ResourceLocation id) {
        if (id != null)
            PROFILES.remove(id);
    }

    public static void clear() {
        PROFILES.clear();
        GUID_PROFILES.clear();
    }
}
