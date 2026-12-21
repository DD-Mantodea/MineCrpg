package com.mantodea.minecrpg.engine.resource;

import net.minecraft.world.entity.LivingEntity;

public record FixedValueProvider(double value) implements ValueProvider {
    @Override
    public double get(LivingEntity entity) {
        return value;
    }
}
