package com.mantodea.minecrpg.engine.ai.combat;

import java.util.HashMap;

import net.minecraft.resources.ResourceLocation;

public final class NpcCombatAiRegistry {
    private static final HashMap<ResourceLocation, NpcCombatProfile> PROFILES = new HashMap<>();

    private NpcCombatAiRegistry() {}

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
    }
}
