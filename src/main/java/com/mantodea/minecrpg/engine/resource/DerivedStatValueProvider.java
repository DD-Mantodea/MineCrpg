package com.mantodea.minecrpg.engine.resource;

import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public record DerivedStatValueProvider(ResourceLocation statId) implements ValueProvider {
    @Override
    public double get(Entity entity) {
        if (!(entity instanceof LivingEntity living))
            throw new IllegalArgumentException("derived stat provider requires a living entity");

        return DerivedStatAccess.getValue(living, statId);
    }
}
