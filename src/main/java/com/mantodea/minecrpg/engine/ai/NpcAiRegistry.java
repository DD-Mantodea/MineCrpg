package com.mantodea.minecrpg.engine.ai;

import java.util.HashMap;

import net.minecraft.resources.ResourceLocation;

public final class NpcAiRegistry {
    private static final HashMap<ResourceLocation, NpcAiProfile> PROFILES = new HashMap<>();

    private NpcAiRegistry() {}

    public static void register(NpcAiProfile profile) {
        if (profile == null)
            throw new IllegalArgumentException("AI profile cannot be null");

        var previous = PROFILES.putIfAbsent(profile.id(), profile);

        if (previous != null)
            throw new IllegalArgumentException("AI profile already exists: " + profile.id());
    }

    public static NpcAiProfile get(ResourceLocation id) {
        return id == null ? null : PROFILES.get(id);
    }

    public static void clear() {
        PROFILES.clear();
    }
}
