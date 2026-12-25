package com.mantodea.minecrpg.engine.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.region.RegionRegistry;
import com.mantodea.minecrpg.engine.region.RegionSpawnRegistry;
import com.mantodea.minecrpg.engine.region.RegionTriggerRegistry;

class ContentRuntimeTest {
    private static final UUID REGION_TEMPLATE = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID REGION_ENTITY = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID TRIGGER_TEMPLATE = UUID.fromString("10000000-0000-0000-0000-000000000002");
    private static final UUID TRIGGER_ENTITY = UUID.fromString("20000000-0000-0000-0000-000000000002");
    private static final UUID SPAWN_TEMPLATE = UUID.fromString("10000000-0000-0000-0000-000000000003");
    private static final UUID SPAWN_ENTITY = UUID.fromString("20000000-0000-0000-0000-000000000003");
    private static final UUID NPC_TEMPLATE = UUID.fromString("10000000-0000-0000-0000-000000000004");
    private static final UUID SCRIPT = UUID.fromString("10000000-0000-0000-0000-000000000005");

    @AfterEach
    void clear() {
        ContentCatalog.clear();
        RegionRegistry.clear();
        RegionTriggerRegistry.clear();
        RegionSpawnRegistry.clear();
    }

    @Test
    void buildsRuntimeDefinitionsFromCatalogPlacements() {
        var json = """
            {
              "templates": [
                {
                  "guid": "10000000-0000-0000-0000-000000000001",
                  "type": "minecrpg:region",
                  "data": {"bounds": [0, 0, 0, 20, 10, 20]}
                },
                {
                  "guid": "10000000-0000-0000-0000-000000000002",
                  "type": "minecrpg:trigger",
                  "scriptGuid": "10000000-0000-0000-0000-000000000005",
                  "data": {"bounds": [1, 1, 1, 3, 3, 3], "oneShot": false}
                },
                {
                  "guid": "10000000-0000-0000-0000-000000000004",
                  "type": "minecrpg:npc",
                  "scriptGuid": "10000000-0000-0000-0000-000000000005",
                  "data": {"npcType": "xteamy_ruleset:bandit"}
                },
                {
                  "guid": "10000000-0000-0000-0000-000000000003",
                  "type": "minecrpg:spawn",
                  "data": {"npcTemplateGuid": "10000000-0000-0000-0000-000000000004"}
                }
              ],
              "placements": [
                {
                  "entityGuid": "20000000-0000-0000-0000-000000000001",
                  "rootTemplateGuid": "10000000-0000-0000-0000-000000000001",
                  "dimension": "minecraft:overworld",
                  "x": 0, "y": 0, "z": 0
                },
                {
                  "entityGuid": "20000000-0000-0000-0000-000000000002",
                  "rootTemplateGuid": "10000000-0000-0000-0000-000000000002",
                  "dimension": "minecraft:overworld",
                  "x": 5, "y": 5, "z": 5,
                  "regionGuid": "20000000-0000-0000-0000-000000000001"
                },
                {
                  "entityGuid": "20000000-0000-0000-0000-000000000003",
                  "rootTemplateGuid": "10000000-0000-0000-0000-000000000003",
                  "dimension": "minecraft:overworld",
                  "x": 7, "y": 5, "z": 7,
                  "regionGuid": "20000000-0000-0000-0000-000000000001"
                }
              ]
            }
            """;

        assertTrue(ContentCatalog.loadSource(json, "runtime-test"));
        ContentRuntime.load();

        var region = RegionRegistry.all().get(0);
        assertEquals(REGION_ENTITY, region.id());
        assertEquals(REGION_TEMPLATE, region.rootTemplateGuid());
        assertEquals(REGION_ENTITY, region.entityGuid());

        var trigger = RegionTriggerRegistry.all().get(0);
        assertEquals(TRIGGER_ENTITY, trigger.id());
        assertEquals(REGION_ENTITY, trigger.regionId());
        assertEquals(TRIGGER_TEMPLATE, trigger.rootTemplateGuid());
        assertEquals(TRIGGER_ENTITY, trigger.entityGuid());

        var spawn = RegionSpawnRegistry.all().get(0);
        assertEquals(SPAWN_ENTITY, spawn.id());
        assertEquals(REGION_ENTITY, spawn.regionId());
        assertEquals(NPC_TEMPLATE, spawn.rootTemplateGuid());
        assertEquals(SPAWN_ENTITY, spawn.entityGuid());
    }
}
