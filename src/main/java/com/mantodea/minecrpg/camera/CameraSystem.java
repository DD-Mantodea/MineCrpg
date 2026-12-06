package com.mantodea.minecrpg.camera;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;

public final class CameraSystem {
    private final CameraConfig config;

    private CameraState state;
    private CameraController controller;

    public CameraSystem() {
        config = new CameraConfig();
    }

    public CameraConfig getConfig() {
        return config;
    }

    public Optional<CameraState> getState() {
        return Optional.ofNullable(state);
    }

    public Optional<CameraController> getController() {
        return Optional.ofNullable(controller);
    }

    public boolean hasWorld() {
        return state != null;
    }

    public void onWorldJoin(Vec3 initialFocus) {
        Objects.requireNonNull(initialFocus);

        state = new CameraState(config, initialFocus);
        controller = new CameraController(state);
    }

    public void onWorldLeave() {
        state = null;
        controller = null;
    }

    public void onDimensionChange(Vec3 newFocus) {
        Objects.requireNonNull(newFocus);

        if (state == null)
            return;

        if (state.getMode() == CameraMode.FOLLOW)
            state.releaseFollow();

        state.synchronizeFocusPosition(newFocus);
    }
}
