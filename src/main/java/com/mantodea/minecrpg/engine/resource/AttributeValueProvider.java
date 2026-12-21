package com.mantodea.minecrpg.engine.resource;

import com.mantodea.minecrpg.engine.attribute.AttributeAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public record AttributeValueProvider(ResourceLocation attributeId) implements ValueProvider {
    @Override
    public double get(Entity entity) {
        if (!(entity instanceof LivingEntity living))
            throw new IllegalArgumentException("attribute provider requires a living entity");

        return AttributeAccess.getValue(living, attributeId);
    }
}
