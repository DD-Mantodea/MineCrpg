package com.mantodea.minecrpg.camera;

public class CameraConfig {
    private float yaw;

    private float pitch;

    private float defaultZoom;

    private float minZoom;

    private float maxZoom;

    private float movementSpeed;

    private float followSmoothing;

    private float nearPlane;

    private float farPlane;

    public CameraConfig(float yaw, float pitch, float defaultZoom, float minZoom, float maxZoom, float movementSpeed, float followSmoothing, float nearPlane, float farPlane) {
        if (minZoom < 0 || maxZoom < minZoom) {
            throw new IllegalArgumentException("Invalid zoom range");
        }

        if (defaultZoom < minZoom || defaultZoom > maxZoom) {
            throw new IllegalArgumentException("Default zoom is outside the allowed range");
        }

        if (movementSpeed <= 0) {
            throw new IllegalArgumentException("Movement speed must be positive");
        }

        if (followSmoothing <= 0) {
            throw new IllegalArgumentException("Follow smoothing must be positive");
        }

        if (nearPlane < 0 || farPlane <= nearPlane) {
            throw new IllegalArgumentException("Invalid clipping planes");
        }

        this.yaw = yaw;
        this.pitch = pitch;
        this.defaultZoom = defaultZoom;
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
        this.movementSpeed = movementSpeed;
        this.followSmoothing = followSmoothing;
        this.nearPlane = nearPlane;
        this.farPlane = farPlane;
    }

    public CameraConfig() {
        this(
            45.0f,
            35.264f,
            32.0f,
            12.0f,
            64.0f,
            12.0f,
            8.0f,
            0.05f,
            256.0f
        );
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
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
}
