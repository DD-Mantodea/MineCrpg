package com.mantodea.minecrpg.engine.npc;

import net.minecraft.resources.ResourceLocation;

/**
 * Per-NpcType animation source.
 *
 * <p>For {@link NpcAnimationMode#VANILLA_MOB}, {@code animationId} is the
 * vanilla entity type whose EMF/Fresh Animations pack should be mirrored.
 * For the other modes it is the Player Animator animation id.</p>
 */
public record NpcAnimationProfile(
    NpcAnimationMode mode,
    ResourceLocation animationId
) {
    public NpcAnimationProfile {
        if (mode == null)
            throw new IllegalArgumentException("animation mode is required");

        if (animationId == null)
            throw new IllegalArgumentException("animation id is required");
    }

    public static NpcAnimationProfile vanillaMob(ResourceLocation entityTypeId) {
        return new NpcAnimationProfile(NpcAnimationMode.VANILLA_MOB, entityTypeId);
    }

    public static NpcAnimationProfile betterCombat(ResourceLocation animationId) {
        return new NpcAnimationProfile(NpcAnimationMode.BETTER_COMBAT, animationId);
    }

    public static NpcAnimationProfile custom(ResourceLocation animationId) {
        return new NpcAnimationProfile(NpcAnimationMode.CUSTOM, animationId);
    }
}
