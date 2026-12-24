package com.mantodea.minecrpg.client;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.animation.NpcAnimationClient;
import com.mantodea.minecrpg.client.input.CameraInputHandler;
import com.mantodea.minecrpg.client.input.MouseClickRouter;
import com.mantodea.minecrpg.client.input.MouseTargetingHandler;
import com.mantodea.minecrpg.client.input.VanillaInputHandler;
import com.mantodea.minecrpg.client.navigation.ClientInteractionHandler;
import com.mantodea.minecrpg.client.navigation.ClientMovementHandler;
import com.mantodea.minecrpg.client.navigation.ClientNavData;
import com.mantodea.minecrpg.client.navigation.ClientNavDataBuilder;
import com.mantodea.minecrpg.client.navigation.ClientPathState;
import com.mantodea.minecrpg.client.navigation.ClientPathfindingHandler;
import com.mantodea.minecrpg.client.render.ClientNavMeshRenderer;
import com.mantodea.minecrpg.client.render.ClientPathRenderer;
import com.mantodea.minecrpg.client.render.MouseTargetRenderer;
import com.mantodea.minecrpg.client.render.RegionDebugRenderer;
import com.mantodea.minecrpg.client.render.TargetModeRenderer;
import com.mantodea.minecrpg.client.session.ClientSessionState;
import com.mantodea.minecrpg.engine.turn.TurnClientStateStore;
import com.mantodea.minecrpg.client.inventory.ManagedInventoryStore;
import com.mantodea.minecrpg.navigation.NavMesh;
import com.mantodea.minecrpg.navigation.derive.NavMeshBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientRuntime {
    private final ClientSessionState sessionState;

    private final CameraSystem cameraSystem;

    private final CameraInputHandler cameraInputHandler;

    private final MouseTargetingHandler mouseTargetingHandler;

    private final ClientNavDataBuilder clientNavDataBuilder;

    private final ClientNavMeshRenderer clientNavMeshRenderer;

    private final RegionDebugRenderer regionDebugRenderer;

    private final ClientPathfindingHandler pathfindingHandler;

    private final ClientMovementHandler movementHandler;

    private final ClientInteractionHandler interactionHandler;

    private final ExecutorService navVisualExecutor = Executors.newSingleThreadExecutor(runnable -> {
        var thread = new Thread(runnable, "MineCrpg-NavVisual");
        thread.setDaemon(true);
        return thread;
    });

    private Future<NavMesh> pendingBaseMesh;

    private ClientNavData navData;

    public ClientRuntime() {
        sessionState = new ClientSessionState();

        cameraSystem = new CameraSystem();

        var pathState = new ClientPathState();

        clientNavDataBuilder = new ClientNavDataBuilder();

        clientNavMeshRenderer = new ClientNavMeshRenderer();
        regionDebugRenderer = new RegionDebugRenderer();

        pathfindingHandler = new ClientPathfindingHandler(pathState, () -> navData);

        movementHandler = new ClientMovementHandler(pathState, sessionState);

        interactionHandler = new ClientInteractionHandler(pathfindingHandler);

        cameraInputHandler = new CameraInputHandler(cameraSystem);

        new VanillaInputHandler(sessionState);

        mouseTargetingHandler = new MouseTargetingHandler(cameraSystem, sessionState, new MouseClickRouter(interactionHandler, pathfindingHandler), pathfindingHandler);

        new MouseTargetRenderer(mouseTargetingHandler);

        new ClientPathRenderer(pathState);

        new TargetModeRenderer();

        new ClientWorldHandler(this);
    }

    



    public void stopMovement() {
        pathfindingHandler.clear();
        movementHandler.clear();
    }

    public void clearNavData() {
        cancelNavMeshBuild();
        navData = null;
        pathfindingHandler.clear();
    }

    public ClientPathfindingHandler getPathfindingHandler() {
        return pathfindingHandler;
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }

    public ClientSessionState getSessionState() {
        return sessionState;
    }



    public void startNavMeshBuild(ClientLevel level, BlockPos min, BlockPos max) {
        cancelPendingBaseMesh();

        clientNavDataBuilder.start(level, min, max);
    }

    public boolean tickNavMeshBuild() {
        if (pendingBaseMesh != null) {
            if (!pendingBaseMesh.isDone())
                return false;

            var future = pendingBaseMesh;

            pendingBaseMesh = null;

            try {
                var baseMesh = future.get();

                clientNavMeshRenderer.setSurfaces(baseMesh.surfaces());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException exception) {
                MineCrpg.LOGGER.warn("[NavPerf] visual mesh build failed", exception.getCause());
            } catch (CancellationException ignored) {
            }

            return true;
        }

        if (!clientNavDataBuilder.isActive())
            return true;

        var result = clientNavDataBuilder.tick();

        if (result.isEmpty())
            return false;

        navData = result.get();

        pathfindingHandler.prewarm(Minecraft.getInstance().level);

        var snapshot = navData.snapshot();

        var submittedAt = System.nanoTime();

        pendingBaseMesh = navVisualExecutor.submit(() -> {
            var startedAt = System.nanoTime();

            var baseMesh = NavMeshBuilder.derive(snapshot, 0, 1);

            MineCrpg.LOGGER.info(
                "[NavPerf] visual mesh build={}ms submittedToStart={}ms",
                (System.nanoTime() - startedAt) / 1_000_000.0,
                (startedAt - submittedAt) / 1_000_000.0
            );

            return baseMesh;
        });

        return false;
    }

    public void cancelNavMeshBuild() {
        clientNavDataBuilder.cancel();

        cancelPendingBaseMesh();
    }

    private void cancelPendingBaseMesh() {
        if (pendingBaseMesh == null)
            return;

        pendingBaseMesh.cancel(true);

        pendingBaseMesh = null;
    }

    public void onWorldLeave() {
        sessionState.deactivate();

        cameraInputHandler.resetMouseRotation();

        cameraSystem.onWorldLeave();

        cancelNavMeshBuild();
        TurnClientStateStore.reset();

        NpcAnimationClient.clear();



        ManagedInventoryStore.clear();

        mouseTargetingHandler.clear();

        navData = null;

        clientNavMeshRenderer.clear();

        pathfindingHandler.clear();

        movementHandler.clear();

        interactionHandler.clear();
    }
}
