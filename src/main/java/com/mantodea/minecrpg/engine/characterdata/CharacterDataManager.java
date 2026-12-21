package com.mantodea.minecrpg.engine.characterdata;

import com.mantodea.minecrpg.engine.attribute.AttributeAccess;
import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;
import com.mantodea.minecrpg.engine.resource.ResourceAccess;
import com.mantodea.minecrpg.engine.resource.ResourceRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class CharacterDataManager {
    private CharacterDataManager() {}

    public static double getAttribute(LivingEntity entity, ResourceLocation id) {
        return AttributeAccess.getValue(entity, id);
    }

    public static double getResource(Entity entity, ResourceLocation id) {
        if (entity.level().isClientSide) {
            var state = CharacterDataSyncStore.getResource(entity.getId(), id.toString());
            return state == null ? ResourceRegistry.require(id).defaultValue() : state.current;
        }

        if (entity instanceof LivingEntity living)
            return ResourceAccess.getCurrent(living, id);

        throw new IllegalArgumentException("resources require a living entity: " + id);
    }

    public static double getResourceMax(Entity entity, ResourceLocation id) {
        if (entity.level().isClientSide) {
            var state = CharacterDataSyncStore.getResource(entity.getId(), id.toString());
            return state == null ? 0.0 : state.max;
        }

        if (entity instanceof LivingEntity living)
            return ResourceAccess.getMax(living, id);

        throw new IllegalArgumentException("resources require a living entity: " + id);
    }

    public static double getResourceRemaining(Entity entity, ResourceLocation id) {
        if (entity.level().isClientSide) {
            var state = CharacterDataSyncStore.getResource(entity.getId(), id.toString());
            return state == null ? 0.0 : state.remaining;
        }

        if (entity instanceof LivingEntity living)
            return ResourceAccess.getRemaining(living, id);

        throw new IllegalArgumentException("resources require a living entity: " + id);
    }

    public static double getDerivedStat(Entity entity, ResourceLocation id) {
        if (entity.level().isClientSide) {
            var value = CharacterDataSyncStore.getDerived(entity.getId(), id.toString());

            if (value == null)
                throw new IllegalStateException("derived stat is not synced: " + id);

            return value;
        }

        if (entity instanceof LivingEntity living)
            return DerivedStatAccess.getValue(living, id);

        throw new IllegalArgumentException("derived stats require a living entity: " + id);
    }

    public static Object get(Entity entity, ResourceLocation id) {
        if (entity.level().isClientSide) {
            var value = CharacterDataSyncStore.getData(entity.getId(), id.toString());
            return value == null ? CharacterDataRegistry.require(id).defaultValue() : value;
        }

        return CharacterDataAccess.get(entity, id);
    }

    public static double getNumber(Entity entity, ResourceLocation id) {
        var value = get(entity, id);

        if (!(value instanceof Number number))
            throw new IllegalArgumentException("character data is not numeric: " + id);

        return number.doubleValue();
    }

    public static String getText(Entity entity, ResourceLocation id) {
        var value = get(entity, id);

        if (!(value instanceof String text))
            throw new IllegalArgumentException("character data is not text: " + id);

        return text;
    }

    public static void set(Entity entity, ResourceLocation id, Object value) {
        if (entity.level().isClientSide)
            throw new IllegalStateException("client character data is read-only");

        CharacterDataAccess.set(entity, id, value);
    }

    public static boolean isVisible(Entity entity, ResourceLocation id) {
        return CharacterDataAccess.isVisible(entity, id);
    }
}
