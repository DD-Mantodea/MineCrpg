package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class ClientPlayerNavProfile {
    private ClientPlayerNavProfile() {}

    public static AgentProfile build(Player player) {
        var halfWidth = player.getBbWidth() / 2.0;

        var height = player.getBbHeight();

        var stepHeight = Math.max(player.maxUpStep(), 1.0);

        var jumpStrength = player.getAttributeValue(Attributes.JUMP_STRENGTH);

        var jumpBoost = player.getEffect(MobEffects.JUMP);

        if (jumpBoost != null)
            jumpStrength += (jumpBoost.getAmplifier() + 1) * 0.1;

        var gravity = player.getAttributeValue(Attributes.GRAVITY);

        var jumpHeight = calculateJumpHeight(jumpStrength, gravity);

        var safeFall = player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);

        var maxFallHeight = safeFall + Math.max(0.0, player.getHealth() - 1.0);

        var moveSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);

        var canFly = player.getAbilities().mayfly || player.isSpectator();

        return new AgentProfile(halfWidth, height, stepHeight, jumpHeight, maxFallHeight, moveSpeed, canFly, false, true);
    }

    private static double calculateJumpHeight(double strength, double gravity) {
        var velocity = strength;

        var height = 0.0;

        for (var i = 0; i < 64 && velocity > 0.0; i++) {
            height += velocity;

            velocity = (velocity - gravity) * 0.98;
        }

        return height;
    }
}
