package com.mantodea.minecrpg.engine.resource;

import com.mantodea.minecrpg.engine.attribute.AttributeAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public record AttributeValueProvider(ResourceLocation attributeId) implements ValueProvider {
    @Override
    public double get(LivingEntity entity) {
        return AttributeAccess.getValue(entity, attributeId);
    }
}
