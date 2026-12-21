package com.mantodea.minecrpg.engine.attribute;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mantodea.minecrpg.engine.characterdata.CharacterDataSyncService;
import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;






public final class AttributeModifiers {
    private record Applied(ResourceLocation attributeId, ResourceLocation modifierId) {}

    private static final Map<UUID, Map<ResourceLocation, Set<Applied>>> SOURCES = new HashMap<>();

    private AttributeModifiers() {}

    public static void add(
        LivingEntity entity,
        ResourceLocation attributeId,
        ResourceLocation sourceId,
        double amount,
        AttributeModifierOperation operation,
        AttributeModifierLifetime lifetime
    ) {
        add(entity, attributeId, sourceId, generatedId(sourceId, attributeId), amount, operation, lifetime);
    }

    public static void add(
        LivingEntity entity,
        ResourceLocation attributeId,
        ResourceLocation sourceId,
        ResourceLocation modifierId,
        double amount,
        AttributeModifierOperation operation,
        AttributeModifierLifetime lifetime
    ) {
        if (entity == null || attributeId == null || sourceId == null || modifierId == null)
            throw new IllegalArgumentException("entity, attribute, source and modifier ids are required");

        var instance = AttributeAccess.instance(entity, attributeId);

        if (instance.getModifier(modifierId) != null)
            throw new IllegalArgumentException("duplicate attribute modifier: " + modifierId);

        var modifier = new AttributeModifier(
            modifierId,
            amount,
            operation.neoForgeOperation()
        );

        if (lifetime == AttributeModifierLifetime.PERMANENT)
            instance.addPermanentModifier(modifier);
        else
            instance.addTransientModifier(modifier);

        DerivedStatAccess.invalidate(entity);
        CharacterDataSyncService.broadcastDerived(entity);

        synchronized (SOURCES) {
            SOURCES
                .computeIfAbsent(entity.getUUID(), ignored -> new HashMap<>())
                .computeIfAbsent(sourceId, ignored -> new HashSet<>())
                .add(new Applied(attributeId, modifierId));
        }
    }

    public static boolean remove(LivingEntity entity, ResourceLocation attributeId, ResourceLocation modifierId) {
        if (entity == null || attributeId == null || modifierId == null)
            return false;

        var instance = AttributeAccess.instance(entity, attributeId);
        var removed = instance.removeModifier(modifierId);

        if (removed) {
            forget(entity.getUUID(), attributeId, modifierId);
            DerivedStatAccess.invalidate(entity);
            CharacterDataSyncService.broadcastDerived(entity);
        }

        return removed;
    }

    public static int removeSource(LivingEntity entity, ResourceLocation sourceId) {
        if (entity == null || sourceId == null)
            return 0;

        var applied = new ArrayList<Applied>();

        synchronized (SOURCES) {
            var bySource = SOURCES.getOrDefault(entity.getUUID(), Map.of());

            if (bySource.containsKey(sourceId))
                applied.addAll(bySource.get(sourceId));
        }

        var removed = 0;

        for (var entry : applied) {
            var instance = AttributeAccess.instance(entity, entry.attributeId());

            if (instance.removeModifier(entry.modifierId()))
                removed++;
        }

        synchronized (SOURCES) {
            var bySource = SOURCES.get(entity.getUUID());

            if (bySource != null) {
                bySource.remove(sourceId);

                if (bySource.isEmpty())
                    SOURCES.remove(entity.getUUID());
            }
        }

        if (removed > 0) {
            DerivedStatAccess.invalidate(entity);
            CharacterDataSyncService.broadcastDerived(entity);
        }

        return removed;
    }

    public static List<AttributeModifier> list(LivingEntity entity, ResourceLocation attributeId) {
        if (entity == null || attributeId == null)
            return List.of();

        return List.copyOf(AttributeAccess.instance(entity, attributeId).getModifiers());
    }

    public static ResourceLocation generatedId(ResourceLocation sourceId, ResourceLocation attributeId) {
        if (sourceId == null || attributeId == null)
            throw new IllegalArgumentException("source and attribute ids are required");

        var path = sourceId.getPath()
            + "/" + attributeId.getNamespace()
            + "_" + attributeId.getPath();
        return ResourceLocation.fromNamespaceAndPath(sourceId.getNamespace(), path);
    }

    private static void forget(UUID entityId, ResourceLocation attributeId, ResourceLocation modifierId) {
        synchronized (SOURCES) {
            var bySource = SOURCES.get(entityId);

            if (bySource == null)
                return;

            for (var entries : bySource.values())
                entries.remove(new Applied(attributeId, modifierId));

            bySource.entrySet().removeIf(entry -> entry.getValue().isEmpty());

            if (bySource.isEmpty())
                SOURCES.remove(entityId);
        }
    }

    public static void clearAll() {
        synchronized (SOURCES) {
            SOURCES.clear();
        }
    }
}
