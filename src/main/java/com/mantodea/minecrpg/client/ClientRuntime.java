package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.input.CameraInputHandler;

public final class ClientRuntime {
    private final CameraSystem cameraSystem;

    private final ClientWorldHandler worldHandler;

    private final CameraInputHandler cameraInputHandler;

    public ClientRuntime() {
        cameraSystem = new CameraSystem();
        worldHandler = new ClientWorldHandler(this);
        cameraInputHandler = new CameraInputHandler(this);
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }

    public void onWorldLeave() {
        cameraInputHandler.resetMouseRotation();

        cameraSystem.onWorldLeave();
    }
}
