package com.mantodea.minecrpg.engine.resource;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface ValueProvider {
    double get(Entity entity);
}
