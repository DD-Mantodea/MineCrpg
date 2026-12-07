package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.input.CameraInputHandler;
import com.mantodea.minecrpg.client.input.VanillaInputHandler;
import com.mantodea.minecrpg.client.input.MouseTargetingHandler;
import com.mantodea.minecrpg.client.input.MouseTargetRenderer;
import com.mantodea.minecrpg.client.navigation.PathPreviewRenderer;
import com.mantodea.minecrpg.client.navigation.PathPreviewState;

public final class ClientRuntime {
    private final CameraSystem cameraSystem;

    private final ClientWorldHandler worldHandler;

    private final CameraInputHandler cameraInputHandler;

    private final VanillaInputHandler vanillaInputHandler;

    private final MouseTargetingHandler mouseTargetingHandler;

    private final MouseTargetRenderer mouseTargetRenderer;

    private final PathPreviewRenderer pathPreviewRenderer;

    private final PathPreviewState pathPreviewState;

    public ClientRuntime() {
        cameraSystem = new CameraSystem();

        pathPreviewState = new PathPreviewState();
        pathPreviewRenderer = new PathPreviewRenderer(pathPreviewState);

        worldHandler = new ClientWorldHandler(this);
        cameraInputHandler = new CameraInputHandler(this);
        vanillaInputHandler = new VanillaInputHandler(this);
        mouseTargetingHandler = new MouseTargetingHandler(this);
        mouseTargetRenderer = new MouseTargetRenderer(this);
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }

    public PathPreviewState getPathPreviewState() {
        return pathPreviewState;
    }

    public MouseTargetingHandler getMouseTargetingHandler() {
        return mouseTargetingHandler;
    }

    public void onWorldLeave() {
        cameraInputHandler.resetMouseRotation();

        pathPreviewState.clear();

        cameraSystem.onWorldLeave();

        mouseTargetingHandler.clear();
    }
}
