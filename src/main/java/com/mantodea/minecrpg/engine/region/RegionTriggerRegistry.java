package com.mantodea.minecrpg.engine.region;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public final class RegionTriggerRegistry {
    private static final HashMap<ResourceLocation, TriggerDefinition> TRIGGERS = new HashMap<>();

    private RegionTriggerRegistry() {}

    public static void register(TriggerDefinition trigger) {
        Objects.requireNonNull(trigger, "trigger cannot be null");

        if (TRIGGERS.containsKey(trigger.id()))
            throw new IllegalArgumentException("Trigger already exists: " + trigger.id());

        var region = RegionRegistry.get(trigger.regionId()).orElse(null);

        if (region == null)
            throw new IllegalArgumentException("Unknown trigger region: " + trigger.regionId());

        if (!region.dimension().equals(trigger.dimension()))
            throw new IllegalArgumentException("Trigger and region must be in the same dimension: " + trigger.id());

        if (!region.containsBounds(trigger.bounds()))
            throw new IllegalArgumentException("Trigger must be inside its region: " + trigger.id());

        TRIGGERS.put(trigger.id(), trigger);
    }

    public static Optional<TriggerDefinition> get(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");
        return Optional.ofNullable(TRIGGERS.get(id));
    }

    public static ArrayList<TriggerDefinition> forDimension(ResourceLocation dimension) {
        Objects.requireNonNull(dimension, "dimension cannot be null");

        var result = new ArrayList<TriggerDefinition>();
        for (var trigger : TRIGGERS.values()) {
            if (trigger.dimension().equals(dimension))
                result.add(trigger);
        }
        return result;
    }

    public static ArrayList<TriggerDefinition> all() {
        return new ArrayList<>(TRIGGERS.values());
    }

    public static void clear() {
        TRIGGERS.clear();
    }
}
