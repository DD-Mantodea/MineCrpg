package com.mantodea.minecrpg.engine.resource;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mantodea.minecrpg.engine.action.ActionResource;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class EntityActionResources {
    private EntityActionResources() {}

    public static Map<ResourceLocation, ActionResource> forEntity(Entity entity) {
        var resources = new LinkedHashMap<ResourceLocation, ActionResource>();

        if (entity == null)
            return resources;

        for (var definition : ResourceRegistry.definitions()) {
            if (!definition.appliesTo().test(entity))
                continue;

            resources.put(definition.id(), new EntityActionResource(entity, definition.id()));
        }

        return resources;
    }
}
