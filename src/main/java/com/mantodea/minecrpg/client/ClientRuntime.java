package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.input.CameraInputHandler;
import com.mantodea.minecrpg.client.input.MouseTargetingHandler;
import com.mantodea.minecrpg.client.input.MouseTargetRenderer;
import com.mantodea.minecrpg.client.input.VanillaInputHandler;
import com.mantodea.minecrpg.client.navigation.ClientNavData;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshBuilder;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshRenderer;
import com.mantodea.minecrpg.client.navigation.ClientPathRenderer;
import com.mantodea.minecrpg.client.navigation.ClientPathfindingHandler;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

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

    private ClientNavData navData;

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

    public ClientNavData getNavData() {
        return navData;
    }

    public void buildNavMesh(ClientLevel level, BlockPos min, BlockPos max) {
        var scanStart = System.nanoTime();

        navData = clientNavMeshBuilder.build(level, min, max);

        var scanMs = (System.nanoTime() - scanStart) / 1_000_000.0;

        var deriveStart = System.nanoTime();

        var base = NavMeshDeriver.derive(navData.snapshot(), 0, 1);

        var deriveMs = (System.nanoTime() - deriveStart) / 1_000_000.0;

        clientNavMeshRenderer.setSurfaces(base.surfaces());

        MineCrpg.LOGGER.info(
            "Nav geometry built: {} base surfaces, {} directed connections, scan={}ms baseDerive={}ms",
            base.surfaces().getAllSurfaces().size(),
            base.adjacency().size(),
            scanMs, deriveMs
        );
    }

    public void onWorldLeave() {
        cameraInputHandler.resetMouseRotation();

        cameraSystem.onWorldLeave();

        mouseTargetingHandler.clear();

        navData = null;

        clientNavMeshRenderer.clear();

        pathfindingHandler.clear();
    }
}
