package com.mantodea.minecrpg.engine.resource;

import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public record DerivedStatValueProvider(ResourceLocation statId) implements ValueProvider {
    @Override
    public double get(LivingEntity entity) {
        return DerivedStatAccess.getValue(entity, statId);
    }
}
