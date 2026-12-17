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

        if (state.getMode() != CameraMode.FREE) {
            state.setVelocity(Vec3.ZERO);

            return;
        }

        var config = state.getConfig();

        var yawRadians = (float) Math.toRadians(state.getYaw());

        var forwardDirection = new Vec3(-Math.sin(yawRadians), 0, Math.cos(yawRadians));

        var rightDirection = new Vec3(-Math.cos(yawRadians), 0, -Math.sin(yawRadians));

        var movement = forwardDirection.scale(forward).add(rightDirection.scale(right));

        var targetVelocity = movement.scale(config.getMovementSpeed());

        var currentVelocity = state.getVelocity();

        var acceleration = movement.lengthSqr() > 0 
            ? config.getMovementAcceleration()
            : config.getMovementDeceleration();

        var velocityDifference = targetVelocity.subtract(currentVelocity);

        var maxVelocityChange = acceleration * deltaTime;

        var differenceLength = velocityDifference.length();

        if (differenceLength <= maxVelocityChange)
            currentVelocity = targetVelocity;
        else
            currentVelocity = currentVelocity.add(velocityDifference.scale(maxVelocityChange / differenceLength));

        state.setVelocity(currentVelocity);

        state.setFocusPosition(
            state.getFocusPosition().add(currentVelocity.scale(deltaTime))
        );
    }

    public void beginFollow(CameraTarget target, float duration) {
        if (target == null || !Float.isFinite(duration) || duration <= 0.0f)
            return;

        state.beginFollow(target, duration);
    }

    public void updateFollow(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime <= 0.0f)
            return;

        if (state.getMode() != CameraMode.FOLLOW)
            return;

        var target = state.getFollowTarget();

        if (target == null || !target.isValid()) {
            state.releaseFollow();

            return;
        }

        var targetPosition = target.getPosition();

        if (state.isFollowTransitioning()) {
            var elapsed = state.getFollowTransitionElapsed() + deltaTime;

            state.setFollowTransitionElapsed(elapsed);

            var duration = state.getFollowTransitionDuration();

            var progress = Math.clamp(elapsed / duration, 0.0f, 1.0f);

            var eased = progress * progress * (3.0f - 2.0f * progress);

            state.setFocusPosition(
                state.getFollowTransitionStart().lerp(targetPosition, eased)
            );

            if (progress >= 1.0f)
                state.finishFollowTransition();
        } else {
            var alpha = 1.0f - (float) Math.exp(-state.getConfig().getFollowSmoothing() * deltaTime);

            state.setFocusPosition(
                state.getFocusPosition().lerp(targetPosition, alpha)
            );
        }

        state.setVelocity(Vec3.ZERO);
    }

    public void rotate(float deltaYaw) {
        if (!Float.isFinite(deltaYaw))
            return;

        state.setYaw(state.getYaw() + deltaYaw);
    }

    public void zoom(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime <= 0)
            return;

        var currentZoom = state.getCurrentZoom();
        var targetZoom = state.getZoom();

        var difference = targetZoom - currentZoom;

        if (Math.abs(difference) <= 0.010f) {
            state.setCurrentZoom(targetZoom);

            return;
        }

        var smoothingSpeed = 10.0f;

        var alpha = 1.0f - (float) Math.exp(-smoothingSpeed * deltaTime);

        state.setCurrentZoom(currentZoom + difference * alpha);
    }

    public void setFocusPosition(Vec3 position) {
        state.setFocusPosition(position);
    }

    public void adjustZoom(float amount) {
        if (!Float.isFinite(amount))
            return;

        state.setZoom(state.getZoom() + amount);
    }

    public void adjustPitch(float amount) {
        if (!Float.isFinite(amount))
            return;

        state.setPitch(state.getPitch() + amount);
    }

    public void resetZoom() {
        state.setZoom(state.getConfig().getDefaultZoom());
    }

    public CameraState getState() {
        return state;
    }
}
