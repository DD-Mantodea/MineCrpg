package com.mantodea.minecrpg.camera;

import net.minecraft.world.phys.Vec3;

public final class CameraController {
    private final CameraState state;

    public CameraController(CameraState state) {
        this.state = state;
    }

    public void move(float forward, float right, float deltaTime) {
        if (!Float.isFinite(forward) || !Float.isFinite(right) || !Float.isFinite(deltaTime) || deltaTime <= 0)
            return;

        var length = Math.sqrt(forward * forward + right * right);

        if (length > 1) {
            forward /= length;

            right /= length;
        }

        if (forward == 0 && right == 0)
            return;

        if (state.getMode() != CameraMode.FREE)
            return;

        var yawRadians = (float) Math.toRadians(state.getConfig().getYaw());

        var forwardDirection = new Vec3(-Math.sin(yawRadians), 0, Math.cos(yawRadians));

        var rightDirection = new Vec3(Math.cos(yawRadians), 0, Math.sin(yawRadians));

        var movement = forwardDirection.scale(forward).add(rightDirection.scale(right));

        var distance = state.getConfig().getMovementSpeed() * deltaTime;

        state.setFocusPosition(state.getFocusPosition().add(movement.scale(distance)));
    }

    public void setFocusPosition(Vec3 position) {
        state.setFocusPosition(position);
    }

    public void adjustZoom(float amount) {
        if (!Float.isFinite(amount))
            return;

        state.setZoom(state.getZoom() + amount);
    }

    public void resetZoom() {
        state.setZoom(state.getConfig().getDefaultZoom());
    }

    public CameraState getState() {
        return state;
    }
}
