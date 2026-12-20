package com.mantodea.minecrpg.engine.attribute;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;






public final class AttributeRegistry {
    private static final Map<ResourceLocation, AttributeDefinition> DEFINITIONS = new LinkedHashMap<>();

    private AttributeRegistry() {}

    public static synchronized void register(AttributeDefinition definition) {
        if (definition == null)
            throw new IllegalArgumentException("attribute definition is required");

        if (DEFINITIONS.containsKey(definition.id()))
            throw new IllegalArgumentException("duplicate attribute definition: " + definition.id());

        DEFINITIONS.put(definition.id(), definition);
    }

    public static synchronized Optional<AttributeDefinition> get(ResourceLocation id) {
        if (id == null)
            return Optional.empty();

        return Optional.ofNullable(DEFINITIONS.get(id));
    }

    public static synchronized AttributeDefinition require(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("unknown attribute definition: " + id));
    }

    public static synchronized Collection<AttributeDefinition> definitions() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }

    public static void onRegister(RegisterEvent event) {
        if (event.getRegistry(Registries.ATTRIBUTE) == null)
            return;

        synchronized (AttributeRegistry.class) {
            for (var definition : DEFINITIONS.values()) {
                event.register(
                    Registries.ATTRIBUTE,
                    definition.id(),
                    () -> new RangedAttribute(
                        definition.nameKey(),
                        definition.defaultValue(),
                        definition.minValue(),
                        definition.maxValue()
                    ).setSyncable(definition.syncable())
                );
            }
        }
    }

    public static void onModifyEntityAttributes(EntityAttributeModificationEvent event) {
        synchronized (AttributeRegistry.class) {
            for (var definition : DEFINITIONS.values()) {
                var key = ResourceKey.create(Registries.ATTRIBUTE, definition.id());
                var holder = BuiltInRegistries.ATTRIBUTE.getHolder(key);

                if (holder.isEmpty()) {
                    MineCrpg.LOGGER.error(
                        "[MineCrpg-Attribute] attribute was not registered by NeoForge: {}",
                        definition.id()
                    );
                    continue;
                }

                event.add(EntityType.PLAYER, holder.get());
            }
        }
    }

    public static Optional<Holder.Reference<Attribute>> holder(ResourceLocation id) {
        var definition = get(id);

        if (definition.isEmpty())
            return Optional.empty();

        return BuiltInRegistries.ATTRIBUTE.getHolder(
            ResourceKey.create(Registries.ATTRIBUTE, definition.get().id())
        );
    }

    public static Optional<Attribute> resolved(ResourceLocation id) {
        return holder(id).map(Holder.Reference::value);
    }

    public static boolean isRegistered(ResourceLocation id) {
        return resolved(id).isPresent();
    }
}
