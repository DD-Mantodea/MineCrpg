package com.mantodea.minecrpg.camera;

import net.minecraft.world.phys.Vec3;

public final class CameraController {
    private final CameraState state;

    public CameraController(CameraState state) {
        this.state = state;
    }

    public void Move(float forward, float right, float deltaTime) {
        if (Float.isInfinite(forward) || Float.isInfinite(right) || Float.isInfinite(deltaTime) || deltaTime <= 0)
            return;

        double length = Math.sqrt(forward * forward + right * right);

        if (length > 1) {
            forward /= length;

            right /= length;
        }

        if (forward == 0 && right == 0)
            return;

        float yawRadians = (float) Math.toRadians(state.getConfig().getYaw());

        Vec3 forwardDirection = new Vec3(-Math.sin(yawRadians), 0, Math.cos(yawRadians));

        Vec3 rightDirection = new Vec3(Math.cos(yawRadians), 0, Math.sin(yawRadians));

        Vec3 movement = forwardDirection.scale(forward).add(rightDirection.scale(right));

        double distance = state.getConfig().getMovementSpeed() * deltaTime;

        state.setFocusPosition(state.getFocusPosition().add(movement.scale(distance)));
    }

    public void setFocusPosition(Vec3 position) {
        state.setFocusPosition(position);
    }

    public void adjustZoom(float amount) {
        if (Float.isInfinite(amount))
            return;

        state.setZoom(state.getZoom() + amount);
    }

    public CameraState getState() {
        return state;
    }
}
