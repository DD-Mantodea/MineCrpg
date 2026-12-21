package com.mantodea.minecrpg.engine.derived;

import com.mantodea.minecrpg.engine.attribute.AttributeAccess;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataAccess;
import com.mantodea.minecrpg.engine.resource.ResourceAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public final class DerivedStatContext {
    private final LivingEntity entity;

    public DerivedStatContext(LivingEntity entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity is required");

        this.entity = entity;
    }

    public LivingEntity entity() {
        return entity;
    }

    public double getAttribute(ResourceLocation attributeId) {
        return AttributeAccess.getValue(entity, attributeId);
    }

    public double getResource(ResourceLocation resourceId) {
        return ResourceAccess.getCurrent(entity, resourceId);
    }

    public double getDerivedStat(ResourceLocation statId) {
        return DerivedStatAccess.getValue(entity, statId);
    }

    public double getCharacterData(ResourceLocation id) {
        return CharacterDataAccess.getNumber(entity, id);
    }
}
