package com.mantodea.minecrpg.client;

import java.util.Optional;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.input.CameraInputHandler;
import com.mantodea.minecrpg.client.input.VanillaInputHandler;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshBuilder;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshRenderer;
import com.mantodea.minecrpg.client.navigation.ClientPathRenderer;
import com.mantodea.minecrpg.client.navigation.ClientPathfindingHandler;
import com.mantodea.minecrpg.navigation.NavMesh;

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

    private final ClientNavMeshBuilder clientNavMeshBuilder;

    private final ClientNavMeshRenderer clientNavMeshRenderer;

    private final ClientPathfindingHandler pathfindingHandler;

    private final ClientPathRenderer clientPathRenderer;

    private NavMesh navMesh;

    public ClientRuntime() {
        cameraSystem = new CameraSystem();

        worldHandler = new ClientWorldHandler(this);
        cameraInputHandler = new CameraInputHandler(this);
        vanillaInputHandler = new VanillaInputHandler(this);
        mouseTargetingHandler = new MouseTargetingHandler(this);
        mouseTargetRenderer = new MouseTargetRenderer(this);

        clientNavMeshBuilder = new ClientNavMeshBuilder();
        clientNavMeshRenderer = new ClientNavMeshRenderer();

        pathfindingHandler = new ClientPathfindingHandler(this);
        clientPathRenderer = new ClientPathRenderer(this);
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }

    public MouseTargetingHandler getMouseTargetingHandler() {
        return mouseTargetingHandler;
    }

    public ClientPathfindingHandler getPathfindingHandler() {
        return pathfindingHandler;
    }

    public Optional<NavMesh> getNavMesh() {
        return Optional.ofNullable(navMesh);
    }

    public void buildNavMesh(ClientLevel level, BlockPos min, BlockPos max) {
        navMesh = clientNavMeshBuilder.build(level, min, max);

        clientNavMeshRenderer.setSurfaces(navMesh.surfaces());
        
        MineCrpg.LOGGER.info(
            "NavMesh built: {} surfaces, {} directed connections",
            navMesh.surfaces().getAllSurfaces().size(),
            navMesh.adjacency().size()
        );
    }

    public void onWorldLeave() {
        cameraInputHandler.resetMouseRotation();

        cameraSystem.onWorldLeave();

        mouseTargetingHandler.clear();

        navMesh = null;

        clientNavMeshRenderer.clear();

        pathfindingHandler.clear();
    }
}
