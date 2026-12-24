package com.mantodea.minecrpg.engine.content;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.region.RegionDefinition;
import com.mantodea.minecrpg.engine.region.RegionRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionTriggerRegistry;
import com.mantodea.minecrpg.engine.region.SpawnDefinition;
import com.mantodea.minecrpg.engine.region.TriggerDefinition;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ContentRuntime {
    private ContentRuntime() {}

    public static void load(MinecraftServer server) {
        load();
    }

    public static void load() {
        RegionRegistry.clear();
        RegionTriggerRegistry.clear();
        RegionSpawnRegistry.clear();

        var regions = new HashMap<UUID, ResourceLocation>();
        var pendingRegions = new ArrayList<Placement>();

        for (var placement : ContentCatalog.placements()) {
            var template = ContentCatalog.template(placement.rootTemplateGuid()).orElse(null);

            if (template != null && "region".equals(template.type().getPath()))
                pendingRegions.add(placement);
        }

        while (!pendingRegions.isEmpty()) {
            var progress = false;

            for (var iterator = pendingRegions.iterator(); iterator.hasNext();) {
                var placement = iterator.next();
                var template = ContentCatalog.template(placement.rootTemplateGuid()).orElse(null);

                if (template == null)
                    continue;

                var bounds = regionBounds(template.data(), placement);
                if (bounds == null) {
                    MineCrpg.LOGGER.warn("Region template {} has no valid bounds", template.guid());
                    iterator.remove();
                    continue;
                }

                var parentGuid = uuid(template.data(), "parentGuid");
                var parentId = parentGuid == null ? null : regions.get(parentGuid);

                if (parentGuid != null && parentId == null)
                    continue;

                var id = entityId(placement.entityGuid());

                try {
                    RegionRegistry.register(new RegionDefinition(
                        id,
                        placement.dimension(),
                        bounds,
                        parentId,
                        template.guid(),
                        placement.entityGuid()
                    ));
                    regions.put(placement.entityGuid(), id);
                    iterator.remove();
                    progress = true;
                } catch (RuntimeException exception) {
                    MineCrpg.LOGGER.warn("Failed to register region {} from content", placement.entityGuid(), exception);
                    iterator.remove();
                    progress = true;
                }
            }

            if (!progress) {
                MineCrpg.LOGGER.warn("Unresolved region placements: {}", pendingRegions.size());
                break;
            }
        }

        MineCrpg.LOGGER.info(
            "[ContentRuntime] loaded regions={} triggers={} spawns={}",
            RegionRegistry.all().size(),
            RegionTriggerRegistry.all().size(),
            RegionSpawnRegistry.all().size()
        );

        for (var placement : ContentCatalog.placements()) {
            var template = ContentCatalog.template(placement.rootTemplateGuid()).orElse(null);
            if (template == null)
                continue;

            try {
                if ("trigger".equals(template.type().getPath()))
                    registerTrigger(placement, template, regions);
                else if ("spawn".equals(template.type().getPath()))
                    registerSpawn(placement, template, regions);
            } catch (RuntimeException exception) {
                MineCrpg.LOGGER.warn("Failed to register content placement {}", placement.entityGuid(), exception);
            }
        }

        MineCrpg.LOGGER.info(
            "[ContentRuntime] final regions={} triggers={} spawns={}",
            RegionRegistry.all().size(),
            RegionTriggerRegistry.all().size(),
            RegionSpawnRegistry.all().size()
        );
    }

    private static void registerTrigger(Placement placement, RootTemplate template, HashMap<UUID, ResourceLocation> regions) {
        var regionId = regions.get(placement.regionGuid());
        var bounds = relativeBounds(template.data(), placement.position());

        if (regionId == null || bounds == null)
            return;

        MineCrpg.LOGGER.info(
            "[ContentRuntime] trigger {} region={} bounds={} template={}",
            placement.entityGuid(), regionId, bounds, template.guid()
        );
        RegionTriggerRegistry.register(new TriggerDefinition(
            entityId(placement.entityGuid()),
            regionId,
            placement.dimension(),
            bounds,
            template.data().has("oneShot") && template.data().get("oneShot").getAsBoolean(),
            template.guid(),
            placement.entityGuid()
        ));
    }

    private static void registerSpawn(Placement placement, RootTemplate template, HashMap<UUID, ResourceLocation> regions) {
        var regionId = regions.get(placement.regionGuid());
        var npcTemplateGuid = uuid(template.data(), "npcTemplateGuid");
        var npcType = npcType(template.data(), npcTemplateGuid);

        if (regionId == null || npcType == null)
            return;

        MineCrpg.LOGGER.info(
            "[ContentRuntime] spawn {} region={} npcType={} npcTemplate={}",
            placement.entityGuid(), regionId, npcType, npcTemplateGuid
        );
        RegionSpawnRegistry.register(new SpawnDefinition(
            entityId(placement.entityGuid()),
            regionId,
            placement.dimension(),
            placement.position(),
            placement.yaw(),
            npcType,
            npcTemplateGuid,
            placement.entityGuid()
        ));
    }

    private static ResourceLocation npcType(JsonObject data, UUID npcTemplateGuid) {
        if (data.has("npcType"))
            return ResourceLocation.tryParse(data.get("npcType").getAsString());

        if (npcTemplateGuid == null)
            return null;

        var npcTemplate = ContentCatalog.template(npcTemplateGuid).orElse(null);

        if (npcTemplate == null || !npcTemplate.data().has("npcType"))
            return null;

        return ResourceLocation.tryParse(npcTemplate.data().get("npcType").getAsString());
    }

    private static AABB regionBounds(JsonObject data, Placement placement) {
        var values = boundsArray(data);

        if (values == null)
            return null;

        return new AABB(values[0], values[1], values[2], values[3], values[4], values[5]);
    }

    private static AABB relativeBounds(JsonObject data, Vec3 origin) {
        var values = boundsArray(data);

        if (values == null)
            return null;

        return new AABB(
            origin.x + values[0],
            origin.y + values[1],
            origin.z + values[2],
            origin.x + values[3],
            origin.y + values[4],
            origin.z + values[5]
        );
    }

    private static double[] boundsArray(JsonObject data) {
        if (!data.has("bounds") || !data.get("bounds").isJsonArray())
            return null;

        JsonArray array = data.getAsJsonArray("bounds");

        if (array.size() != 6)
            return null;

        try {
            var values = new double[6];
            for (var i = 0; i < 6; i++)
                values[i] = array.get(i).getAsDouble();
            return values;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static ResourceLocation entityId(UUID entityGuid) {
        return ResourceLocation.fromNamespaceAndPath("content", entityGuid.toString());
    }

    private static UUID uuid(JsonObject data, String key) {
        if (!data.has(key))
            return null;

        try {
            return UUID.fromString(data.get(key).getAsString());
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
