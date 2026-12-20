package com.mantodea.minecrpg.animation;

import net.minecraft.server.level.ServerPlayer;





@FunctionalInterface
public interface AnimationBackend {
    void play(ServerPlayer player, AnimationContext context);
}
