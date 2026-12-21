package com.mantodea.minecrpg.engine.characterdata;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;
import com.mantodea.minecrpg.engine.derived.DerivedStatRegistry;
import com.mantodea.minecrpg.engine.resource.ResourceAccess;
import com.mantodea.minecrpg.engine.resource.ResourceDefinition;
import com.mantodea.minecrpg.engine.resource.ResourceRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class CharacterDataSyncService {
    private static final Gson GSON = new Gson();

    private CharacterDataSyncService() {}

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;

        var level = player.level();

        if (level instanceof ServerLevel serverLevel) {
            for (var entity : serverLevel.getAllEntities())
                sendFull(player, entity);
        }
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getOriginal() instanceof ServerPlayer original))
            return;

        var oldData = original.getPersistentData();
        var newData = player.getPersistentData();

        for (var key : new String[] { "minecrpg_character_data", "minecrpg_resources", "minecrpg_managed_inventory" }) {
            if (oldData.contains(key, 10))
                newData.put(key, oldData.getCompound(key).copy());
        }
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            sendFull(player, player);
    }

    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player)
            sendFull(player, event.getTarget());
    }

    public static void sendFull(ServerPlayer player, Entity entity) {
        if (entity == null || entity.level().isClientSide)
            return;

        var model = buildFull(entity);

        if (model.resources.isEmpty() && model.derived.isEmpty() && model.data.isEmpty())
            return;

        PacketDistributor.sendToPlayer(player, new CharacterDataSyncPayload(GSON.toJson(model)));
    }

    public static void broadcastDerived(Entity entity) {
        if (!(entity instanceof LivingEntity living) || entity.level().isClientSide)
            return;

        var model = new CharacterDataSyncModel();
        model.entityId = living.getId();
        model.full = false;
        model.derived = collectDerived(living);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(living, new CharacterDataSyncPayload(GSON.toJson(model)));
    }

    public static void broadcastResource(Entity entity, ResourceLocation id) {
        if (entity == null || entity.level().isClientSide)
            return;

        var definition = ResourceRegistry.get(id).orElse(null);

        if (definition == null)
            return;

        var model = new CharacterDataSyncModel();
        model.entityId = entity.getId();
        model.full = false;

        if (definition.syncable()) {
            try {
                model.resources.put(id.toString(), resourceState(entity, definition));
            } catch (IllegalArgumentException | IllegalStateException exception) {
            }
        }

        if (entity instanceof LivingEntity living)
            model.derived = collectDerived(living);

        if (model.resources.isEmpty() && model.derived.isEmpty())
            return;

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            entity,
            new CharacterDataSyncPayload(GSON.toJson(model))
        );
    }

    public static void broadcastData(Entity entity, ResourceLocation id) {
        if (entity == null || entity.level().isClientSide)
            return;

        var definition = CharacterDataRegistry.get(id).orElse(null);

        if (definition == null || !definition.syncable())
            return;

        var model = new CharacterDataSyncModel();
        model.entityId = entity.getId();
        model.full = false;

        try {
            model.data.put(id.toString(), CharacterDataAccess.get(entity, id));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return;
        }

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            entity,
            new CharacterDataSyncPayload(GSON.toJson(model))
        );
    }

    private static CharacterDataSyncModel buildFull(Entity entity) {
        var model = new CharacterDataSyncModel();
        model.entityId = entity.getId();
        model.full = true;

        for (var definition : ResourceRegistry.definitions())
            collectResource(entity, definition, model.resources);

        for (var definition : CharacterDataRegistry.definitions()) {
            if (!definition.syncable())
                continue;

            try {
                if (definition.appliesTo().test(entity))
                    model.data.put(definition.id().toString(), CharacterDataAccess.get(entity, definition.id()));
            } catch (IllegalArgumentException | IllegalStateException exception) {
            }
        }

        if (entity instanceof LivingEntity living)
            model.derived = collectDerived(living);

        return model;
    }

    private static Map<String, Double> collectDerived(LivingEntity entity) {
        var values = new LinkedHashMap<String, Double>();

        for (var definition : DerivedStatRegistry.definitions()) {
            try {
                values.put(definition.id().toString(), DerivedStatAccess.getValue(entity, definition.id()));
            } catch (IllegalArgumentException | IllegalStateException exception) {
            }
        }

        return values;
    }

    private static void collectResource(
        Entity entity,
        ResourceDefinition definition,
        Map<String, CharacterDataSyncModel.ResourceState> target
    ) {
        if (!definition.syncable())
            return;

        try {
            if (definition.appliesTo().test(entity))
                target.put(definition.id().toString(), resourceState(entity, definition));
        } catch (IllegalArgumentException | IllegalStateException exception) {
        }
    }

    private static CharacterDataSyncModel.ResourceState resourceState(
        Entity entity,
        ResourceDefinition definition
    ) {
        var state = new CharacterDataSyncModel.ResourceState();
        state.current = ResourceAccess.getCurrent(entity, definition.id());
        state.max = ResourceAccess.getMax(entity, definition.id());
        state.remaining = ResourceAccess.getRemaining(entity, definition.id());
        return state;
    }
}
