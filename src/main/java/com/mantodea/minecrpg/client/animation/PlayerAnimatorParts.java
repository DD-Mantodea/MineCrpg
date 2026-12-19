package com.mantodea.minecrpg.client.animation;

import java.util.Set;

import com.mantodea.minecrpg.mixin.AnimationStackAccessor;

import dev.kosmx.playerAnim.api.layered.AnimationContainer;
import dev.kosmx.playerAnim.api.layered.AnimationStack;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import net.minecraft.world.entity.LivingEntity;

final class PlayerAnimatorParts {
    private PlayerAnimatorParts() {}

    static boolean isActive(LivingEntity entity) {
        return entity instanceof IAnimatedPlayer animated && animated.getAnimationStack().isActive();
    }

    static void collect(LivingEntity entity, Set<PlayerBodyPart> out) {
        if (entity instanceof IAnimatedPlayer animated)
            collect(animated.getAnimationStack(), out);
    }

    private static void collect(IAnimation animation, Set<PlayerBodyPart> out) {
        if (animation instanceof KeyframeAnimationPlayer player) {
            if (player.isActive()) {
                for (var entry : player.bodyParts.entrySet()) {
                    var bodyPart = entry.getValue();

                    if (bodyPart.part != null && bodyPart.part.isEnabled()) {
                        var part = PlayerBodyPart.byAnimatorPartName(entry.getKey());

                        if (part != null)
                            out.add(part);
                    }
                }
            }
        } else if (animation instanceof ModifierLayer<?> layer) {
            var inner = layer.getAnimation();

            if (inner != null)
                collect(inner, out);
        } else if (animation instanceof AnimationContainer<?> container) {
            var inner = container.getAnim();

            if (inner != null)
                collect(inner, out);
        } else if (animation instanceof AnimationStack stack) {
            for (var layer : ((AnimationStackAccessor) stack).minecrpg$getLayers()) {
                if (layer != null && layer.getRight() != null)
                    collect(layer.getRight(), out);
            }
        }
    }
}
