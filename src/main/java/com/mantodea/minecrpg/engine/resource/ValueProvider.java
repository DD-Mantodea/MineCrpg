package com.mantodea.minecrpg.engine.resource;

import net.minecraft.world.entity.LivingEntity;

@FunctionalInterface
public interface ValueProvider {
    double get(LivingEntity entity);
}
