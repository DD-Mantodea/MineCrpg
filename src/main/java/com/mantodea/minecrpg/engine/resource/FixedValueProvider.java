package com.mantodea.minecrpg.engine.resource;

import net.minecraft.world.entity.Entity;

public record FixedValueProvider(double value) implements ValueProvider {
    @Override
    public double get(Entity entity) {
        return value;
    }
}
