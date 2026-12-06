package com.mantodea.minecrpg.camera;

public class CameraConfig {
    private final float yaw;

    private final float pitch;

    private final float minPitch;

    private final float maxPitch;

    private final float defaultZoom;

    private final float minZoom;

    private final float maxZoom;

    private final float movementSpeed;

    private final float followSmoothing;

    private final float nearPlane;

    private final float farPlane;

    private final float movementAcceleration;

    private final float movementDeceleration;

    public CameraConfig(float yaw, float pitch, float minPitch, float maxPitch, float defaultZoom, float minZoom, float maxZoom, float movementSpeed, float followSmoothing, float nearPlane, float farPlane, float movementAcceleration, float movementDeceleration) {
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) 
            throw new IllegalArgumentException("Invalid camera angles");

        if (!Float.isFinite(minPitch) || !Float.isFinite(maxPitch) || minPitch <= 0 || maxPitch < minPitch)
            throw new IllegalArgumentException("Invalid pitch range");

        if (pitch < minPitch || pitch > maxPitch)
            throw new IllegalArgumentException("Pitch is outside the allowed range");

        if (!Float.isFinite(minZoom) || !Float.isFinite(maxZoom) || minZoom <= 0 || maxZoom < minZoom)
            throw new IllegalArgumentException("Invalid zoom range");

        if (!Float.isFinite(defaultZoom) || defaultZoom < minZoom || defaultZoom > maxZoom)
            throw new IllegalArgumentException("Default zoom is outside the allowed range");

        if (!Float.isFinite(movementSpeed) || movementSpeed <= 0)
            throw new IllegalArgumentException("Movement speed must be positive");

        if (!Float.isFinite(followSmoothing) || followSmoothing <= 0)
            throw new IllegalArgumentException("Follow smoothing must be positive");

        if (!Float.isFinite(nearPlane) || !Float.isFinite(farPlane) || nearPlane < 0 || farPlane <= nearPlane)
            throw new IllegalArgumentException("Invalid clipping planes");

        if (!Float.isFinite(movementAcceleration) || movementAcceleration <= 0)
            throw new IllegalArgumentException("Movement acceleration must be positive");

        if (!Float.isFinite(movementDeceleration) || movementDeceleration <= 0)
            throw new IllegalArgumentException("Movement deceleration must be positive");

        this.yaw = yaw;
        this.pitch = pitch;
        this.minPitch = minPitch;
        this.maxPitch = maxPitch;
        this.defaultZoom = defaultZoom;
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
        this.movementSpeed = movementSpeed;
        this.followSmoothing = followSmoothing;
        this.nearPlane = nearPlane;
        this.farPlane = farPlane;
        this.movementAcceleration = movementAcceleration;
        this.movementDeceleration = movementDeceleration;
    }

    public CameraConfig() {
        this(
            45.0f,
            35.264f,
            20.0f,
            90.0f,
            32.0f,
            12.0f,
            64.0f,
            30.0f,
            8.0f,
            0.05f,
            256.0f,
            40.0f,
            60.0f
        );
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public float getMinPitch() {
        return minPitch;
    }

    public float getMaxPitch() {
        return maxPitch;
    }

    public float getDefaultZoom() {
        return defaultZoom;
    }

    public float getMinZoom() {
        return minZoom;
    }

    public float getMaxZoom() {
        return maxZoom;
    }

    public float getMovementSpeed() {
        return movementSpeed;
    }

    public float getFollowSmoothing() {
        return followSmoothing;
    }

    public float getNearPlane() {
        return nearPlane;
    }

    public float getFarPlane() {
        return farPlane;
    }

    public float getMovementAcceleration() {
        return movementAcceleration;
    }

    public float getMovementDeceleration() {
        return movementDeceleration;
    }
}
