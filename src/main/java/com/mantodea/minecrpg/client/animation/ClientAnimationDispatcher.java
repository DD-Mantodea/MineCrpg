package com.mantodea.minecrpg.client.animation;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.animation.AnimationRoute;
import com.mantodea.minecrpg.animation.AnimationRouteSelector;
import com.mantodea.minecrpg.animation.AnimationType;
import com.mantodea.minecrpg.animation.EntityAnimationPayload;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.bettercombat.logic.AnimatedHand;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.List;
import net.bettercombat.client.animation.AttackAnimationSubStack;

/**
 * Single client entry point for EMF and Player Animator animation requests.
 * Only one route is selected per request, preventing Player Extension and
 * Better Combat from animating the same attack at once.
 */
public final class ClientAnimationDispatcher {
    private static final int ANIMATION_LAYER = 2;

    private static final Map<UUID, LayerHandle> LAYER_HANDLES = new HashMap<>();

    private static long nextLayerToken;

    private record LayerHandle(long token, int ticksLeft, KeyframeAnimationPlayer animation, int stopTick) {}

    public static int currentAnimationTick(UUID playerId) {
        var handle = LAYER_HANDLES.get(playerId);

        if (handle == null)
            return -1;

        if (handle.animation() != null)
            return handle.animation().getTick();

        return Math.min(handle.stopTick(), Math.max(0, handle.stopTick() + 5 - handle.ticksLeft()));
    }

    public static int currentAnimationStopTick(UUID playerId) {
        var handle = LAYER_HANDLES.get(playerId);

        if (handle == null)
            return -1;

        if (handle.animation() != null)
            return Math.max(handle.animation().getData().endTick, handle.animation().getData().stopTick);

        return handle.stopTick();
    }

    private ClientAnimationDispatcher() {}

    public static void onClientTick(ClientTickEvent.Post event) {
        NpcAnimationClient.tick();

        // Remove our temporary layer when the animation has finished. Leaving
        // it attached can keep overriding the resource-pack walking pose.
        var iterator = LAYER_HANDLES.entrySet().iterator();

        while (iterator.hasNext()) {
            var entry = iterator.next();
            var handle = entry.getValue();

            var level = Minecraft.getInstance().level;
            var player = level == null ? null : level.getPlayerByUUID(entry.getKey());

            if (handle.ticksLeft() > 1) {
                entry.setValue(new LayerHandle(handle.token(), handle.ticksLeft() - 1, handle.animation(), handle.stopTick()));

                if (handle.animation() != null && handle.ticksLeft() % 5 == 0) {
                    var data = handle.animation().getData();
                    MineCrpg.LOGGER.info(
                        "[MineCrpg-AnimDebug] layer tick player={} tick={} active={} left={} animTicks={}-{} stop={}",
                        entry.getKey(),
                        handle.animation().getTick(),
                        handle.animation().isActive(),
                        handle.ticksLeft(),
                        data.beginTick,
                        data.endTick,
                        data.stopTick
                    );
                }

                continue;
            }

            iterator.remove();

            if (player instanceof AbstractClientPlayer clientPlayer && handle.animation() != null) {
                PlayerAnimationAccess.getPlayerAnimLayer(clientPlayer).removeLayer(ANIMATION_LAYER);
                MineCrpg.LOGGER.info("[MineCrpg-AnimDebug] layer removed player={}", entry.getKey());
            }
        }
    }

    public static void handle(EntityAnimationPayload payload) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;

        if (level == null)
            return;

        var entity = level.getEntity(payload.entityId());

        if (entity == null)
            return;

        var type = parseType(payload.animationType());
        var route = AnimationRouteSelector.select(entity, type);

        MineCrpg.LOGGER.info(
            "[MineCrpg-Anim] client dispatch entity={} type={} route={} animation={}",
            entity.getId(),
            type,
            route,
            payload.animationId()
        );

        if (entity instanceof NpcEntity) {
            if (route == AnimationRoute.BETTER_COMBAT || route == AnimationRoute.PLAYER_ANIMATOR) {
                var animation = loadAnimation(payload.animationId());

                if (animation != null)
                    NpcAnimationClient.play(entity.getId(), animation);
            }

            if (route == AnimationRoute.EMF_VANILLA
                && (type == AnimationType.ATTACK || type == AnimationType.HIT))
                NpcAnimationClient.cueVanillaSwing(entity.getId());

            // VANILLA_MOB is rendered through a vanilla entity renderer so
            // EMF/Fresh Animations can own its model and animation pack.
            return;
        }

        if (!(entity instanceof AbstractClientPlayer player))
            return;

        switch (route) {
            case BETTER_COMBAT -> playBetterCombat(player, payload);
            case PLAYER_ANIMATOR -> playPlayerAnimator(player, payload.animationId());
            case PLAYER_EXTENSION, EMF_VANILLA -> {
                // Player Extension / Touch'n Motion / EMF owns this route.
            }
        }
    }

    private static AnimationType parseType(String value) {
        try {
            return AnimationType.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return AnimationType.CUSTOM;
        }
    }

    private static KeyframeAnimationPlayer loadAnimation(ResourceLocation id) {
        if (id == null)
            return null;

        var playable = PlayerAnimationRegistry.getAnimation(id);

        if (playable == null) {
            MineCrpg.LOGGER.warn("[MineCrpg-Anim] missing Player Animator animation {}", id);
            return null;
        }

        var actual = playable.playAnimation();
        return actual instanceof KeyframeAnimationPlayer keyframe ? keyframe : null;
    }

    private static void playBetterCombat(AbstractClientPlayer player, EntityAnimationPayload payload) {
        try {
            var animationId = payload.animationId();

            if (animationId == null
                || "minecraft:idle".equals(animationId.toString())
                || "bettercombat:idle".equals(animationId.toString())) {
                animationId = ResourceLocation.fromNamespaceAndPath(
                    "bettercombat",
                    "one_handed_slash_horizontal_right"
                );
            }

            var animation = loadAnimation(animationId);

            if (animation == null)
                return;

            var stopTick = Math.max(animation.getData().endTick, animation.getData().stopTick);
            var length = Math.max(1.0F, animation.getData().endTick);
            var upswing = 0.5F;

            if (player instanceof PlayerAttackAnimatable animatable) {
                animatable.playAttackAnimation(
                    animationId.toString(),
                    AnimatedHand.MAIN_HAND,
                    length,
                    upswing
                );
                forceNativePlaybackSpeed(player);
                LAYER_HANDLES.put(
                    player.getUUID(),
                    new LayerHandle(++nextLayerToken, stopTick + 5, null, stopTick)
                );
                MineCrpg.LOGGER.info(
                    "[MineCrpg-AnimDebug] bettercombat native playback player={} anim={} speed=1.0 stop={}",
                    player.getName().getString(),
                    animationId,
                    stopTick
                );
            }
        } catch (RuntimeException | LinkageError exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-Anim] Better Combat attack playback failed", exception);
        }
    }

    private static void playPlayerAnimator(AbstractClientPlayer player, ResourceLocation id) {
        var animation = loadAnimation(id);

        if (animation == null)
            return;

        try {
            playOnTemporaryLayer(player, animation);
        } catch (RuntimeException | LinkageError exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-Anim] Player Animator playback failed", exception);
        }
    }

    /**
     * Better Combat remaps the animation speed to weapon attack cooldown.
     * For MineCrpg actions we keep its animation layer, mirror and modifiers,
     * but force the actual transmission speed to 1x authored speed.
     */
    private static void forceNativePlaybackSpeed(AbstractClientPlayer player) {
        try {
            var field = AbstractClientPlayer.class.getDeclaredField("attackAnimation");
            field.setAccessible(true);
            var stack = (AttackAnimationSubStack) field.get(player);
            stack.speed.set(1.0F, List.of());
        } catch (ReflectiveOperationException | RuntimeException exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-AnimDebug] failed to force native animation speed", exception);
        }
    }

    private static void playOnTemporaryLayer(AbstractClientPlayer player, KeyframeAnimationPlayer animation) {
        var layer = PlayerAnimationAccess.getPlayerAnimLayer(player);
        layer.removeLayer(ANIMATION_LAYER);
        layer.addAnimLayer(ANIMATION_LAYER, animation);

        var stopTick = Math.max(animation.getData().endTick, animation.getData().stopTick);
        LAYER_HANDLES.put(player.getUUID(), new LayerHandle(++nextLayerToken, stopTick + 5, animation, stopTick));

        var data = animation.getData();
        MineCrpg.LOGGER.info(
            "[MineCrpg-AnimDebug] layer added player={} uuid={} layer={} animActive={} animClass={} animTicks={}-{} stop={} loop={}",
            player.getName().getString(),
            player.getUUID(),
            ANIMATION_LAYER,
            animation.isActive(),
            animation.getClass().getName(),
            data.beginTick,
            data.endTick,
            data.stopTick,
            animation.isInfinite()
        );
    }
}
