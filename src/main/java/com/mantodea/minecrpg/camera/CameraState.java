package com.mantodea.minecrpg.camera;

import java.util.Objects;

import net.minecraft.world.phys.Vec3;

public class CameraState {
    private final CameraConfig config;

    private Vec3 focusPosition;

    private float zoom;

    private CameraMode mode;

    private CameraTarget followTarget;

    public CameraState(CameraConfig config, Vec3 focusPosition) {
        this.config = Objects.requireNonNull(config);
        this.focusPosition = Objects.requireNonNull(focusPosition);

        this.zoom = config.getDefaultZoom();
        this.mode = CameraMode.FREE;
        this.followTarget = null;
    }

    public CameraConfig getConfig() {
        return config;
    }

    public Vec3 getFocusPosition() {
        return focusPosition;
    }

    public void setFocusPosition(Vec3 focusPosition) {
        this.focusPosition = Objects.requireNonNull(focusPosition);
    }

    public float getZoom() {
        return zoom;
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
        this.zoom = config.getDefaultZoom();
        this.mode = CameraMode.FREE;
        this.followTarget = null;
    }
}
