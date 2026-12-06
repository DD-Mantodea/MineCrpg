package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.camera.CameraSystem;

public final class ClientRuntime {
    private final CameraSystem cameraSystem;
    private final ClientWorldHandler worldHandler;

    public ClientRuntime() {
        cameraSystem = new CameraSystem();
        worldHandler = new ClientWorldHandler(this);
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }
}
