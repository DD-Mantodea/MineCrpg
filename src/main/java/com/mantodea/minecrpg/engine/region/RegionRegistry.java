package com.mantodea.minecrpg.engine.region;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class RegionRegistry {
    private static final HashMap<ResourceLocation, RegionDefinition> REGIONS = new HashMap<>();

    private RegionRegistry() {}

    public static void register(RegionDefinition region) {
        Objects.requireNonNull(region, "region cannot be null");

        if (REGIONS.containsKey(region.id()))
            throw new IllegalArgumentException("Region already exists: " + region.id());

        RegionDefinition parent = region.hasParent() ? REGIONS.get(region.parentId()) : null;

        if (region.hasParent()) {
            if (parent == null)
                throw new IllegalArgumentException("Unknown parent region: " + region.parentId());

            if (!parent.dimension().equals(region.dimension()))
                throw new IllegalArgumentException("Region and parent must be in the same dimension: " + region.id());

            if (!parent.containsBounds(region.bounds()))
                throw new IllegalArgumentException("Region must be inside its parent: " + region.id());
        }

        for (var existing : REGIONS.values()) {
            if (!existing.dimension().equals(region.dimension()))
                continue;

            if (!Objects.equals(existing.parentId(), region.parentId()))
                continue;

            if (existing.overlaps(region.bounds()))
                throw new IllegalArgumentException("Sibling regions overlap: " + existing.id() + " and " + region.id());
        }

        REGIONS.put(region.id(), region);
    }

    public static Optional<RegionDefinition> get(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");
        return Optional.ofNullable(REGIONS.get(id));
    }

    public static Optional<RegionDefinition> parentOf(RegionDefinition region) {
        Objects.requireNonNull(region, "region cannot be null");
        return region.hasParent() ? get(region.parentId()) : Optional.empty();
    }

    public static ArrayList<RegionDefinition> childrenOf(ResourceLocation id) {
        Objects.requireNonNull(id, "id cannot be null");

        var result = new ArrayList<RegionDefinition>();
        for (var region : REGIONS.values()) {
            if (Objects.equals(region.parentId(), id))
                result.add(region);
        }
        return result;
    }

    public static Optional<RegionDefinition> findAt(ServerLevel level, Vec3 position) {
        Objects.requireNonNull(level, "level cannot be null");
        return findAt(level.dimension().location(), position);
    }

    public static Optional<RegionDefinition> findAt(ResourceLocation dimension, Vec3 position) {
        Objects.requireNonNull(dimension, "dimension cannot be null");
        Objects.requireNonNull(position, "position cannot be null");

        RegionDefinition selected = null;
        var selectedDepth = -1;

        for (var region : REGIONS.values()) {
            if (!region.dimension().equals(dimension))
                continue;

            if (!region.contains(position.x, position.y, position.z))
                continue;

            var depth = depthOf(region);
            if (depth > selectedDepth) {
                selected = region;
                selectedDepth = depth;
            }
        }

        return Optional.ofNullable(selected);
    }

    public static ArrayList<RegionDefinition> all() {
        return new ArrayList<>(REGIONS.values());
    }

    public static void clear() {
        REGIONS.clear();
    }

    private static int depthOf(RegionDefinition region) {
        var depth = 0;
        var current = region;

        while (current.hasParent()) {
            current = REGIONS.get(current.parentId());
            if (current == null)
                break;
            depth++;
        }

        return depth;
    }
}
