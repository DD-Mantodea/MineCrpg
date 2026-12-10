package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.input.CameraInputHandler;
import com.mantodea.minecrpg.client.input.VanillaInputHandler;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshBuilder;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshRenderer;
import com.mantodea.minecrpg.navigation.core.navmesh.NavMesh;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

import com.mantodea.minecrpg.client.input.MouseTargetingHandler;
import com.mantodea.minecrpg.client.input.MouseTargetRenderer;

public final class ClientRuntime {
    private final CameraSystem cameraSystem;

    private final ClientWorldHandler worldHandler;

    private final CameraInputHandler cameraInputHandler;

    private final VanillaInputHandler vanillaInputHandler;

    private final MouseTargetingHandler mouseTargetingHandler;

    private final MouseTargetRenderer mouseTargetRenderer;

    private final ClientNavMeshRenderer navMeshRenderer;

    private NavMesh navMesh;

    public ClientRuntime() {
        cameraSystem = new CameraSystem();

        worldHandler = new ClientWorldHandler(this);
        cameraInputHandler = new CameraInputHandler(this);
        vanillaInputHandler = new VanillaInputHandler(this);
        mouseTargetingHandler = new MouseTargetingHandler(this);
        mouseTargetRenderer = new MouseTargetRenderer(this);

        navMeshRenderer = new ClientNavMeshRenderer(this);
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }

    public MouseTargetingHandler getMouseTargetingHandler() {
        return mouseTargetingHandler;
    }

    public NavMesh getNavMesh() {
        return navMesh;
    }

    public void setNavMesh(NavMesh navMesh) {
        this.navMesh = navMesh;
    }

    public void rebuildNavMesh(ClientLevel level, BlockPos minInclusive, BlockPos maxExclusive, ClientNavMeshBuilder.Settings settings) {
        navMesh = ClientNavMeshBuilder.build(level, minInclusive, maxExclusive, settings);
    }

    public void onWorldLeave() {
        cameraInputHandler.resetMouseRotation();

        cameraSystem.onWorldLeave();

        mouseTargetingHandler.clear();

        navMesh = null;
    }
}
