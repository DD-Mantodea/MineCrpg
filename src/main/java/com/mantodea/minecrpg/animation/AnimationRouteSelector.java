package com.mantodea.minecrpg.animation;

import com.mantodea.minecrpg.engine.npc.NpcAnimationMode;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

/**
 * Compatibility policy between Player Extension and Better Combat.
 *
 * <p>Better Combat owns attack animation playback when it is installed; other
 * player states remain on the Player Extension/EMF route so both stacks do not
 * fight over the same arm channels.</p>
 */
public final class AnimationRouteSelector {
    private AnimationRouteSelector() {}

    public static AnimationRoute select(Entity entity, AnimationType type) {
        if (entity instanceof NpcEntity npc) {
            var profile = npc.getNpcType().animationProfile();

            return switch (profile.mode()) {
                case VANILLA_MOB -> AnimationRoute.EMF_VANILLA;
                case BETTER_COMBAT -> AnimationRoute.BETTER_COMBAT;
                case CUSTOM -> AnimationRoute.PLAYER_ANIMATOR;
            };
        }

        if (entity instanceof Player) {
            if (type == AnimationType.ATTACK && ModList.get().isLoaded("bettercombat"))
                return AnimationRoute.BETTER_COMBAT;

            return AnimationRoute.PLAYER_EXTENSION;
        }

        return AnimationRoute.EMF_VANILLA;
    }
}
