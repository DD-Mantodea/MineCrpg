package com.mantodea.minecrpg.engine.region;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.engine.script.TriggerScripts;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class RegionTriggerService {
    public record TriggerActor(UUID id, Vec3 position, boolean alive) {
        public TriggerActor {
            Objects.requireNonNull(id, "id cannot be null");
            Objects.requireNonNull(position, "position cannot be null");
        }
    }

    private static final HashMap<ResourceKey<Level>, RegionTriggerService> SERVICES = new HashMap<>();

    private final ResourceLocation dimension;
    private final ServerLevel level;
    private final IEventBus events = BusBuilder.builder().build();
    private final HashMap<UUID, TriggerRuntime> runtimes = new HashMap<>();
    private final RegionTriggerState state;

    public RegionTriggerService(ResourceLocation dimension) {
        this.dimension = Objects.requireNonNull(dimension, "dimension cannot be null");
        this.level = null;
        this.state = new RegionTriggerState();
    }

    private RegionTriggerService(ServerLevel level) {
        this.dimension = level.dimension().location();
        this.level = level;
        this.state = level.getData(RegionTriggerAttachments.STATE.get());
    }

    public static RegionTriggerService get(ServerLevel level) {
        Objects.requireNonNull(level, "level cannot be null");
        return SERVICES.computeIfAbsent(level.dimension(), ignored -> new RegionTriggerService(level));
    }

    public static void clearAll() {
        SERVICES.clear();
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        for (var level : event.getServer().getAllLevels()) {
            TriggerScripts.install(level);
            get(level).tick();
        }
    }

    public ResourceLocation dimension() {
        return dimension;
    }

    public IEventBus events() {
        return events;
    }

    public void tick() {
        if (level == null)
            return;

        var actors = new ArrayList<TriggerActor>();

        for (var entity : level.getAllEntities()) {
            if (!(entity instanceof Player) && !(entity instanceof NpcEntity))
                continue;

            actors.add(new TriggerActor(entity.getUUID(), entity.position(), entity.isAlive()));
        }

        update(actors);
    }

    public void update(Collection<TriggerActor> actors) {
        Objects.requireNonNull(actors, "actors cannot be null");

        refreshRuntimes();

        for (var runtime : runtimes.values()) {
            var current = new HashSet<UUID>();

            for (var actor : actors) {
                if (!actor.alive())
                    continue;

                if (runtime.definition.contains(actor.position().x, actor.position().y, actor.position().z))
                    current.add(actor.id());
            }

            var left = new HashSet<>(runtime.occupants);
            left.removeAll(current);

            var entered = new HashSet<>(current);
            entered.removeAll(runtime.occupants);

            runtime.occupants.clear();
            runtime.occupants.addAll(current);

            for (var entityId : left) {
                events.post(new TriggerEvents.TriggerLeft(
                    runtime.definition.id(),
                    runtime.definition.regionId(),
                    entityId,
                    dimension,
                    runtime.definition.entityGuid(),
                    runtime.definition.rootTemplateGuid()
                ));
            }

            if (runtime.definition.oneShot() && runtime.firedOnce)
                continue;

            for (var entityId : entered) {
                events.post(new TriggerEvents.TriggerEntered(
                    runtime.definition.id(),
                    runtime.definition.regionId(),
                    entityId,
                    dimension,
                    runtime.definition.entityGuid(),
                    runtime.definition.rootTemplateGuid()
                ));
            }

            if (runtime.definition.oneShot() && !entered.isEmpty()) {
                runtime.firedOnce = true;
                state.markFiredOnce(runtime.definition.id());
            }
        }
    }

    public void reset() {
        state.clear();
        for (var runtime : runtimes.values()) {
            runtime.occupants.clear();
            runtime.firedOnce = false;
        }
    }

    public void reset(UUID triggerId) {
        Objects.requireNonNull(triggerId, "triggerId cannot be null");

        state.clearFiredOnce(triggerId);
        var runtime = runtimes.get(triggerId);
        if (runtime != null)
            runtime.firedOnce = false;
    }

    private void refreshRuntimes() {
        for (var trigger : RegionTriggerRegistry.forDimension(dimension)) {
            runtimes.computeIfAbsent(
                trigger.id(),
                ignored -> new TriggerRuntime(trigger, state.isFiredOnce(trigger.id()))
            );
        }
    }
}
