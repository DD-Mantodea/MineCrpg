package com.mantodea.minecrpg.animation;

import java.util.EnumMap;
import java.util.Map;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Gameplay-facing animation dispatcher. Gameplay code requests an animation
 * type; concrete backends decide whether it is rendered by vanilla, EMF or an
 * installed animation mod.
 */
public final class AnimationService {
    private static final Map<AnimationType, AnimationBackend> BACKENDS =
        new EnumMap<>(AnimationType.class);

    private AnimationService() {}

    public static void register(AnimationType type, AnimationBackend backend) {
        if (type != null && backend != null)
            BACKENDS.put(type, backend);
    }

    public static void play(ServerPlayer player, AnimationType type, AnimationContext context) {
        if (player == null || type == null)
            return;

        var backend = BACKENDS.get(type);

        MineCrpg.LOGGER.info(
            "[MineCrpg-Anim] dispatch type={} player={} backend={} context={}",
            type,
            player.getName().getString(),
            backend == null ? null : backend.getClass().getName(),
            context
        );

        if (backend != null)
            backend.play(player, context == null ? AnimationContext.empty() : context);
    }

    public static void playPickup(ServerPlayer player, int itemEntityId, int amount) {
        play(player, AnimationType.PICKUP_ITEM, new AnimationContext(itemEntityId, amount));
    }

    /**
     * Code-triggered animation for any entity, including NPCs. Selection of
     * EMF / Player Extension / Better Combat is performed on the client.
     */
    public static void trigger(Entity entity, AnimationType type, ResourceLocation animationId) {
        if (entity == null || type == null || entity.level().isClientSide)
            return;

        var payload = new EntityAnimationPayload(
            entity.getId(),
            type.name(),
            animationId == null ? ResourceLocation.withDefaultNamespace("idle") : animationId,
            1.0F
        );

        if (entity instanceof ServerPlayer player)
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload);
        else
            PacketDistributor.sendToPlayersTrackingEntity(entity, payload);

        MineCrpg.LOGGER.info(
            "[MineCrpg-Anim] trigger entity={} type={} animation={}",
            entity.getName().getString(),
            type,
            payload.animationId()
        );
    }
}
