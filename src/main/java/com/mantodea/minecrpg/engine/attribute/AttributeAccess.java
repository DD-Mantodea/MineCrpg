package com.mantodea.minecrpg.engine.attribute;

import com.mantodea.minecrpg.engine.characterdata.CharacterDataSyncService;
import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;





public final class AttributeAccess {
    private AttributeAccess() {}

    public static AttributeInstance instance(LivingEntity entity, ResourceLocation id) {
        if (entity == null)
            throw new IllegalArgumentException("entity is required");

        var holder = AttributeRegistry.holder(id)
            .orElseGet(() -> {
                throw new IllegalArgumentException("attribute is not registered: " + id);
            });
        var instance = entity.getAttributes().getInstance(holder);

        if (instance == null)
            throw new IllegalStateException("entity does not have attribute: " + id);

        return instance;
    }

    public static double getBaseValue(LivingEntity entity, ResourceLocation id) {
        return instance(entity, id).getBaseValue();
    }

    public static double getValue(LivingEntity entity, ResourceLocation id) {
        return instance(entity, id).getValue();
    }

    public static void setBaseValue(LivingEntity entity, ResourceLocation id, double value) {
        instance(entity, id).setBaseValue(value);
        DerivedStatAccess.invalidate(entity);
        CharacterDataSyncService.broadcastDerived(entity);
    }
}
