package com.mantodea.minecrpg.engine.resource;

import com.mantodea.minecrpg.engine.characterdata.CharacterDataSyncService;
import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class ResourceAccess {
    private static final String STORAGE_KEY = "minecrpg_resources";

    private ResourceAccess() {}

    public static boolean applies(Entity entity, ResourceLocation id) {
        return entity != null && ResourceRegistry.require(id).appliesTo().test(entity);
    }

    public static double getCurrent(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        var tag = storage(entity);
        var key = definition.id().toString();

        if (!tag.contains(key))
            return definition.defaultValue();

        return tag.getDouble(key);
    }

    public static double getRemaining(Entity entity, ResourceLocation id) {
        return getMax(entity, id) - getCurrent(entity, id);
    }

    public static double getMax(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        var max = definition.maxProvider().get(entity);

        if (Double.isNaN(max) || Double.isInfinite(max))
            throw new IllegalStateException("invalid resource maximum: " + id);
        if (max < definition.minValue())
            throw new IllegalStateException("resource maximum is below minimum: " + id);

        return max;
    }

    public static void setCurrent(Entity entity, ResourceLocation id, double value) {
        var definition = applicable(entity, id);

        if (Double.isNaN(value) || Double.isInfinite(value))
            throw new IllegalArgumentException("resource value must be finite");

        var max = getMax(entity, id);

        if (value < definition.minValue())
            throw new IllegalArgumentException("resource value is below minimum: " + id);
        if (value > max)
            throw new IllegalArgumentException("resource value exceeds maximum: " + id);

        store(entity, id, value);
    }

    public static double consume(Entity entity, ResourceLocation id, double amount) {
        var definition = applicable(entity, id);
        var current = getCurrent(entity, id);
        var max = getMax(entity, id);
        var next = definition.behavior().onConsume(
            new ResourceContext(entity, definition, current, max),
            amount
        );

        if (Double.isNaN(next) || Double.isInfinite(next))
            throw new IllegalStateException("resource behavior produced an invalid value: " + id);

        store(entity, id, next);
        return next;
    }

    public static double restore(Entity entity, ResourceLocation id, double amount) {
        var definition = applicable(entity, id);
        var current = getCurrent(entity, id);
        var max = getMax(entity, id);
        var next = definition.behavior().onRestore(
            new ResourceContext(entity, definition, current, max),
            amount
        );

        if (Double.isNaN(next) || Double.isInfinite(next))
            throw new IllegalStateException("resource behavior produced an invalid value: " + id);

        store(entity, id, next);
        return next;
    }

    public static double recalculateMax(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        var current = getCurrent(entity, id);
        var max = getMax(entity, id);
        var next = definition.behavior().onMaxChanged(
            new ResourceContext(entity, definition, current, max),
            max
        );

        if (Double.isNaN(next) || Double.isInfinite(next))
            throw new IllegalStateException("resource behavior produced an invalid value: " + id);

        store(entity, id, next);
        return next;
    }

    public static void reset(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        setCurrent(entity, id, definition.defaultValue());
    }

    private static ResourceDefinition applicable(Entity entity, ResourceLocation id) {
        if (entity == null || id == null)
            throw new IllegalArgumentException("entity and resource id are required");

        var definition = ResourceRegistry.require(id);

        if (!definition.appliesTo().test(entity))
            throw new IllegalArgumentException("resource is not applicable to this entity: " + id);

        return definition;
    }

    private static CompoundTag storage(Entity entity) {
        var root = entity.getPersistentData();

        if (!root.contains(STORAGE_KEY, 10))
            root.put(STORAGE_KEY, new CompoundTag());

        return root.getCompound(STORAGE_KEY);
    }

    private static void store(Entity entity, ResourceLocation id, double value) {
        storage(entity).putDouble(id.toString(), value);
        if (entity instanceof LivingEntity living)
            DerivedStatAccess.invalidate(living);
        CharacterDataSyncService.broadcastResource(entity, id);
    }
}
