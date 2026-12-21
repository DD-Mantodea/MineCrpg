package com.mantodea.minecrpg.client.navigation;

import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;

public final class ClientMovementInputDriver {
    private float lastYaw;

    private boolean hasLastYaw;

    public void beginWalk(LocalPlayer player) {
        player.setSprinting(true);
    }

    public void endWalk(LocalPlayer player) {
        player.setSprinting(false);

        hasLastYaw = false;
    }

    public void driveWalk(LocalPlayer player, Input input) {
        player.setSprinting(true);

        input.forwardImpulse = 1.0f;

        input.leftImpulse = 0.0f;

        input.jumping = false;
    }

    public void driveClimb(LocalPlayer player, Input input, boolean forward) {
        player.setSprinting(false);

        input.leftImpulse = 0.0f;

        input.jumping = false;

        input.shiftKeyDown = false;

        input.forwardImpulse = forward ? 1.0f : 0.0f;
    }

    public void driveFlight(Input input, double dy) {
        input.forwardImpulse = 1.0f;

        input.leftImpulse = 0.0f;

        input.jumping = dy > 0.1;

        input.shiftKeyDown = dy < -0.1;
    }

    public void setYaw(LocalPlayer player, float yaw) {
        lastYaw = yaw;

        hasLastYaw = true;

        player.setYRot(yaw);

        player.setYHeadRot(yaw);
    }

    public float getLastYaw() {
        return lastYaw;
    }

    public boolean hasLastYaw() {
        return hasLastYaw;
    }
}
