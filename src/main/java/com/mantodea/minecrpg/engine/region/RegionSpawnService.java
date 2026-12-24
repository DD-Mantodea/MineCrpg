package com.mantodea.minecrpg.engine.region;

import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.mantodea.minecrpg.engine.npc.NpcEntities;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;

public final class RegionSpawnService {
    private static final HashMap<ResourceKey<Level>, RegionSpawnService> SERVICES = new HashMap<>();

    private final ResourceLocation dimension;
    private final ServerLevel level;
    private final IEventBus events = BusBuilder.builder().build();
    private final SpawnOwnership ownership = new SpawnOwnership();
    private final RegionSpawnState state;

    private RegionSpawnService(ServerLevel level) {
        this.dimension = level.dimension().location();
        this.level = level;
        this.state = level.getData(RegionSpawnAttachments.SPAWN_STATE.get());

        for (var spawned : state.all())
            ownership.track(spawned);
    }

    public static RegionSpawnService get(ServerLevel level) {
        Objects.requireNonNull(level, "level cannot be null");
        return SERVICES.computeIfAbsent(level.dimension(), ignored -> new RegionSpawnService(level));
    }

    public static void clearAll() {
        SERVICES.clear();
    }

    public ResourceLocation dimension() {
        return dimension;
    }

    public IEventBus events() {
        return events;
    }

    public SpawnOwnership ownership() {
        return ownership;
    }

    public Optional<SpawnedEntity> spawn(SpawnRequest request) {
        Objects.requireNonNull(request, "request cannot be null");

        if (!request.spawn().dimension().equals(dimension))
            return Optional.empty();

        var npc = NpcEntities.NPC.get().create(level);

        if (npc == null)
            return Optional.empty();

        var spawn = request.spawn();
        npc.setNpcTypeId(spawn.npcTypeId());
        npc.setRootTemplateGuid(spawn.rootTemplateGuid());
        npc.moveTo(spawn.position().x, spawn.position().y, spawn.position().z, spawn.yaw(), 0.0F);

        if (!level.addFreshEntity(npc))
            return Optional.empty();

        var spawned = new SpawnedEntity(
            npc.getUUID(),
            spawn.id(),
            spawn.regionId(),
            request.ownerId(),
            request.persistent()
        );

        ownership.track(spawned);
        state.put(spawned);
        events.post(new SpawnEvents.Spawned(spawned));
        return Optional.of(spawned);
    }

    public boolean despawn(UUID entityId) {
        Objects.requireNonNull(entityId, "entityId cannot be null");

        var spawned = ownership.remove(entityId);
        if (spawned.isEmpty())
            return false;

        state.remove(entityId);
        var entity = level.getEntities().get(entityId);
        if (entity != null)
            entity.discard();

        events.post(new SpawnEvents.Despawned(spawned.get()));
        return true;
    }

    public int despawnByOwner(ResourceLocation ownerId) {
        Objects.requireNonNull(ownerId, "ownerId cannot be null");
        return despawnAll(ownership.byOwner(ownerId));
    }

    public int despawnByRegion(ResourceLocation regionId) {
        Objects.requireNonNull(regionId, "regionId cannot be null");
        return despawnAll(ownership.byRegion(regionId));
    }

    public int despawnBySpawn(ResourceLocation spawnId) {
        Objects.requireNonNull(spawnId, "spawnId cannot be null");
        return despawnAll(ownership.bySpawn(spawnId));
    }

    private int despawnAll(Iterable<SpawnedEntity> entries) {
        var count = 0;
        for (var entry : entries) {
            if (despawn(entry.entityId()))
                count++;
        }
        return count;
    }
}
