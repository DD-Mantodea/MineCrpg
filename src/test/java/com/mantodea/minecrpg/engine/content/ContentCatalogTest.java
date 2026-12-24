package com.mantodea.minecrpg.engine.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ContentCatalogTest {
    private static final UUID TEMPLATE_GUID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ENTITY_GUID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @AfterEach
    void clearCatalog() {
        ContentCatalog.clear();
    }

    @Test
    void loadsTemplatesAndPlacementsByGuid() {
        var json = """
            {
              "templates": [
                {
                  "guid": "11111111-1111-1111-1111-111111111111",
                  "type": "minecrpg:trigger",
                  "scriptGuid": "44444444-4444-4444-4444-444444444444"
                }
              ],
              "placements": [
                {
                  "entityGuid": "22222222-2222-2222-2222-222222222222",
                  "rootTemplateGuid": "11111111-1111-1111-1111-111111111111",
                  "dimension": "minecraft:overworld",
                  "x": 10.0,
                  "y": 64.0,
                  "z": -3.0,
                  "yaw": 90.0,
                  "regionGuid": "33333333-3333-3333-3333-333333333333"
                }
              ]
            }
            """;

        var loaded = ContentCatalog.loadSource(json, "test");

        assertTrue(loaded);
        assertEquals(
            UUID.fromString("44444444-4444-4444-4444-444444444444"),
            ContentCatalog.template(TEMPLATE_GUID).orElseThrow().scriptGuid()
        );
        assertEquals(TEMPLATE_GUID, ContentCatalog.placement(ENTITY_GUID).orElseThrow().rootTemplateGuid());
        assertEquals(1, ContentCatalog.placementsForDimension(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "overworld")
        ).size());
    }
}
