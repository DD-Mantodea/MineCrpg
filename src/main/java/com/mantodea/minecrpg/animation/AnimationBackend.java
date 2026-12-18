package com.mantodea.minecrpg.animation;

import net.minecraft.server.level.ServerPlayer;

/**
 * Implementations translate a gameplay animation request into the wire
 * protocol or visual system that renders it.
 */
@FunctionalInterface
public interface AnimationBackend {
    void play(ServerPlayer player, AnimationContext context);
}
