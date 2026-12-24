package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

class RegionTriggerServiceTest {
    private static final ResourceLocation OVERWORLD =
        ResourceLocation.fromNamespaceAndPath("minecraft", "overworld");
    private static final ResourceLocation REGION =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "room");
    private static final ResourceLocation TRIGGER =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "door");

    @AfterEach
    void clearRegistries() {
        RegionTriggerRegistry.clear();
        RegionRegistry.clear();
    }

    @Test
    void emitsEnterAndLeaveOnlyOnMembershipChanges() {
        registerRoomTrigger(false);
        var service = new RegionTriggerService(OVERWORLD);
        var entered = new ArrayList<UUID>();
        var left = new ArrayList<UUID>();
        var actorId = UUID.randomUUID();

        service.events().addListener(TriggerEvents.TriggerEntered.class, event -> entered.add(event.entityId()));
        service.events().addListener(TriggerEvents.TriggerLeft.class, event -> left.add(event.entityId()));

        service.update(List.of(actor(actorId, 15, 5, 15, true)));
        service.update(List.of(actor(actorId, 15, 5, 15, true)));
        assertEquals(1, entered.size());
        assertEquals(0, left.size());

        service.update(List.of(actor(actorId, 50, 5, 50, true)));
        service.update(List.of(actor(actorId, 50, 5, 50, true)));
        assertEquals(1, entered.size());
        assertEquals(1, left.size());
        assertEquals(actorId, left.getFirst());
    }

    @Test
    void emitsLeaveWhenActorDies() {
        registerRoomTrigger(false);
        var service = new RegionTriggerService(OVERWORLD);
        var left = new ArrayList<UUID>();
        var actorId = UUID.randomUUID();

        service.events().addListener(TriggerEvents.TriggerLeft.class, event -> left.add(event.entityId()));

        service.update(List.of(actor(actorId, 15, 5, 15, true)));
        service.update(List.of(actor(actorId, 15, 5, 15, false)));

        assertEquals(1, left.size());
        assertEquals(actorId, left.getFirst());
    }

    @Test
    void oneShotLimitsEnterButStillEmitsLeave() {
        registerRoomTrigger(true);
        var service = new RegionTriggerService(OVERWORLD);
        var entered = new ArrayList<UUID>();
        var left = new ArrayList<UUID>();
        var actorId = UUID.randomUUID();

        service.events().addListener(TriggerEvents.TriggerEntered.class, event -> entered.add(event.entityId()));
        service.events().addListener(TriggerEvents.TriggerLeft.class, event -> left.add(event.entityId()));

        service.update(List.of(actor(actorId, 15, 5, 15, true)));
        service.update(List.of(actor(actorId, 50, 5, 50, true)));
        service.update(List.of(actor(actorId, 15, 5, 15, true)));

        assertEquals(1, entered.size());
        assertEquals(1, left.size());
    }

    @Test
    void resetDoesNotRetriggerWhileActorRemainsInside() {
        registerRoomTrigger(false);
        var service = new RegionTriggerService(OVERWORLD);
        var entered = new ArrayList<UUID>();
        var actorId = UUID.randomUUID();

        service.events().addListener(TriggerEvents.TriggerEntered.class, event -> entered.add(event.entityId()));

        service.update(List.of(actor(actorId, 15, 5, 15, true)));
        service.reset(TRIGGER);
        service.update(List.of(actor(actorId, 15, 5, 15, true)));

        assertEquals(1, entered.size());
    }

    @Test
    void triggerEventsCarryTemplateAndTriggerEntityGuids() {
        var templateGuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        var entityGuid = UUID.fromString("22222222-2222-2222-2222-222222222222");

        RegionRegistry.register(new RegionDefinition(REGION, OVERWORLD, box(0, 0, 0, 100, 30, 100), null));
        RegionTriggerRegistry.register(new TriggerDefinition(
            TRIGGER,
            REGION,
            OVERWORLD,
            box(10, 0, 10, 20, 10, 20),
            false,
            templateGuid,
            entityGuid
        ));

        var service = new RegionTriggerService(OVERWORLD);
        var entered = new ArrayList<TriggerEvents.TriggerEntered>();
        service.events().addListener(TriggerEvents.TriggerEntered.class, entered::add);

        service.update(List.of(actor(UUID.randomUUID(), 15, 5, 15, true)));

        assertEquals(1, entered.size());
        assertEquals(templateGuid, entered.get(0).rootTemplateGuid());
        assertEquals(entityGuid, entered.get(0).triggerEntityGuid());
    }

    @Test
    void rejectsTriggerWithoutMatchingRegion() {
        var trigger = new TriggerDefinition(TRIGGER, REGION, OVERWORLD, box(10, 0, 10, 20, 10, 20), false);

        assertThrows(IllegalArgumentException.class, () -> RegionTriggerRegistry.register(trigger));
    }

    @Test
    void rejectsTriggerOutsideRegionAndDuplicateTrigger() {
        RegionRegistry.register(new RegionDefinition(REGION, OVERWORLD, box(0, 0, 0, 30, 30, 30), null));

        var outside = new TriggerDefinition(TRIGGER, REGION, OVERWORLD, box(20, 0, 20, 40, 10, 40), false);
        assertThrows(IllegalArgumentException.class, () -> RegionTriggerRegistry.register(outside));

        var trigger = new TriggerDefinition(TRIGGER, REGION, OVERWORLD, box(10, 0, 10, 20, 10, 20), false);
        RegionTriggerRegistry.register(trigger);
        assertThrows(IllegalArgumentException.class, () -> RegionTriggerRegistry.register(trigger));
    }

    private static void registerRoomTrigger(boolean oneShot) {
        RegionRegistry.register(new RegionDefinition(REGION, OVERWORLD, box(0, 0, 0, 100, 30, 100), null));
        RegionTriggerRegistry.register(new TriggerDefinition(
            TRIGGER,
            REGION,
            OVERWORLD,
            box(10, 0, 10, 20, 10, 20),
            oneShot
        ));
    }

    private static RegionTriggerService.TriggerActor actor(
        UUID id,
        double x,
        double y,
        double z,
        boolean alive
    ) {
        return new RegionTriggerService.TriggerActor(id, new Vec3(x, y, z), alive);
    }

    private static AABB box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
