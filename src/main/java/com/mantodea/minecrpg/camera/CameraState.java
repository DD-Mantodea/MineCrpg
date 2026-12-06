package com.mantodea.minecrpg.camera;

import java.util.Objects;

import net.minecraft.world.phys.Vec3;

public class CameraState {
    private final CameraConfig config;

    private Vec3 focusPosition;

    private Vec3 previousFocusPosition;

    private Vec3 velocity = Vec3.ZERO;

    private float zoom;

    private float currentZoom;

    private float previousZoom;

    private float yaw;

    private float previousYaw;

    private float pitch;

    private float previousPitch;

    private CameraMode mode;

    private CameraTarget followTarget;

    public CameraState(CameraConfig config, Vec3 focusPosition) {
        this.config = Objects.requireNonNull(config);

        this.focusPosition = Objects.requireNonNull(focusPosition);
        this.previousFocusPosition = this.focusPosition;

        this.zoom = config.getDefaultZoom();
        this.currentZoom = this.zoom;
        this.previousZoom = this.zoom;

        this.yaw = config.getYaw();
        this.previousYaw = this.yaw;

        this.pitch = config.getPitch();
        this.previousPitch = this.pitch;

        this.mode = CameraMode.FREE;
        this.followTarget = null;
    }

    public CameraConfig getConfig() {
        return config;
    }

    public Vec3 getFocusPosition() {
        return focusPosition;
    }

    public Vec3 getPreviousFocusPosition() {
        return previousFocusPosition;
    }

    public Vec3 getVelocity() {
        return velocity;
    }

    public void setVelocity(Vec3 velocity) {
        this.velocity = Objects.requireNonNull(velocity);
    }

    public void setFocusPosition(Vec3 focusPosition) {
        this.focusPosition = Objects.requireNonNull(focusPosition);
    }

    public float getZoom() {
        return zoom;
    }

    public float getCurrentZoom() {
        return currentZoom;
    }

    public float getPreviousZoom() {
        return previousZoom;
    }

    public void setCurrentZoom(float currentZoom) {
        this.currentZoom = currentZoom;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        if (!Float.isFinite(yaw))
            return;

        this.yaw = (yaw % 360.0f + 360.0f) % 360.0f;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        if (!Float.isFinite(pitch))
            return;

        this.pitch = Math.clamp(
            pitch,
            config.getMinPitch(),
            config.getMaxPitch()
        );
    }

    public void setZoom(float zoom) {
        if (!Float.isFinite(zoom))
            return;

        this.zoom = Math.clamp(
            zoom,
            config.getMinZoom(),
            config.getMaxZoom()
        );
    }

    public CameraMode getMode() {
        return mode;
    }

    public CameraTarget getFollowTarget() {
        return followTarget;
    }

    public void beginTick() {
        previousFocusPosition = focusPosition;
        previousYaw = yaw;
        previousPitch = pitch;
        previousZoom = currentZoom;
    }

    public Vec3 getInterpolatedFocusPosition(float partialTick) {
        return previousFocusPosition.lerp(focusPosition, partialTick);
    }

    public void synchronizeFocusPosition(Vec3 focusPosition) {
        this.focusPosition = Objects.requireNonNull(focusPosition);
        this.previousFocusPosition = this.focusPosition;
        this.velocity = Vec3.ZERO;
    }

    public float getInterpolatedYaw(float partialTick) {
        var delta = (yaw - previousYaw + 540.0f) % 360.0f - 180.0f;

        return previousYaw + delta * partialTick;
    }

    public float getInterpolatedPitch(float partialTick) {
        return previousPitch + (pitch - previousPitch) * partialTick;
    }

    public float getInterpolatedZoom(float partialTick) {
        return previousZoom + (currentZoom - previousZoom) * partialTick;
    }

    public void follow(CameraTarget target) {
        this.followTarget = Objects.requireNonNull(target);
        this.mode = CameraMode.FOLLOW;
    }

    public void releaseFollow() {
        this.followTarget = null;
        this.mode = CameraMode.FREE;
    }

    public void setCinematicMode() {
        this.followTarget = null;
        this.mode = CameraMode.CINEMATIC;
    }

    public void reset(Vec3 focusPosition) {
        this.focusPosition = Objects.requireNonNull(focusPosition);
        this.previousFocusPosition = this.focusPosition;
        this.velocity = Vec3.ZERO;
        this.zoom = config.getDefaultZoom();
        this.currentZoom = this.zoom;
        this.previousZoom = this.zoom;
        this.yaw = config.getYaw();
        this.previousYaw = this.yaw;
        this.pitch = config.getPitch();
        this.previousPitch = this.pitch;
        this.mode = CameraMode.FREE;
        this.followTarget = null;
    }
}
