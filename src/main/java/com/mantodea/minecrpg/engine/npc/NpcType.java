package com.mantodea.minecrpg.engine.npc;

import net.minecraft.resources.ResourceLocation;





public final class NpcType {
    private final ResourceLocation id;

    private final String displayName;

    private final NpcAnimationProfile animationProfile;

    private final ResourceLocation aiProfileId;

    public NpcType(ResourceLocation id, String displayName) {
        this(
            id,
            displayName,
            NpcAnimationProfile.betterCombat(
                ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right")
            )
        );
    }

    public NpcType(ResourceLocation id, String displayName, NpcAnimationProfile animationProfile) {
        this(id, displayName, animationProfile, null);
    }

    public NpcType(
        ResourceLocation id,
        String displayName,
        NpcAnimationProfile animationProfile,
        ResourceLocation aiProfileId
    ) {
        if (id == null || displayName == null || displayName.isBlank())
            throw new IllegalArgumentException("NPC type id and display name are required");

        if (animationProfile == null)
            throw new IllegalArgumentException("NPC animation profile is required");

        this.id = id;
        this.displayName = displayName;
        this.animationProfile = animationProfile;
        this.aiProfileId = aiProfileId;
    }

    public ResourceLocation id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public NpcAnimationProfile animationProfile() {
        return animationProfile;
    }

    public ResourceLocation aiProfileId() {
        return aiProfileId;
    }
}
