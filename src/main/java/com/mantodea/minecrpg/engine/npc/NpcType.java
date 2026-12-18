package com.mantodea.minecrpg.engine.npc;

import net.minecraft.resources.ResourceLocation;

/**
 * Data-only NPC type descriptor. Types are registered in the NeoForge
 * registry through {@link NpcTypes}, not hardcoded as an enum.
 */
public final class NpcType {
    private final ResourceLocation id;

    private final String displayName;

    public NpcType(ResourceLocation id, String displayName) {
        if (id == null || displayName == null || displayName.isBlank())
            throw new IllegalArgumentException("NPC type id and display name are required");

        this.id = id;
        this.displayName = displayName;
    }

    public ResourceLocation id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }
}
