package com.mantodea.minecrpg.client;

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
import com.mantodea.minecrpg.client.navigation.NpcAttackController;
import com.mantodea.minecrpg.client.render.ClientNavMeshRenderer;
import com.mantodea.minecrpg.client.render.ClientPathRenderer;
import com.mantodea.minecrpg.client.render.MouseTargetRenderer;
import com.mantodea.minecrpg.client.render.TargetModeRenderer;
import com.mantodea.minecrpg.client.session.ClientSessionState;
import com.mantodea.minecrpg.engine.character.CharacterSyncStore;
import com.mantodea.minecrpg.engine.combat.CombatHudStore;
import com.mantodea.minecrpg.client.inventory.ManagedInventoryStore;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;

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

    private final ClientPathfindingHandler pathfindingHandler;

    private final ClientMovementHandler movementHandler;

    private final ClientInteractionHandler interactionHandler;

    private ClientNavData navData;

    public ClientRuntime() {
        sessionState = new ClientSessionState();

        cameraSystem = new CameraSystem();

        var pathState = new ClientPathState();

        clientNavDataBuilder = new ClientNavDataBuilder();

        clientNavMeshRenderer = new ClientNavMeshRenderer();

        pathfindingHandler = new ClientPathfindingHandler(pathState, () -> navData);

        var npcAttackController = new NpcAttackController(pathfindingHandler);

        NeoForge.EVENT_BUS.addListener(npcAttackController::onClientTick);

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

    /**
     * Stop path following immediately (action targeting must not continue
     * walking while entering target selection).
     */
    public void stopMovement() {
        pathfindingHandler.clear();
        movementHandler.clear();
    }

    public CameraSystem getCameraSystem() {
        return cameraSystem;
    }

    public ClientSessionState getSessionState() {
        return sessionState;
    }

    public void toggleNavMesh() {
        clientNavMeshRenderer.toggle();
    }

    public void buildNavMesh(ClientLevel level, BlockPos min, BlockPos max) {
        var scanStart = System.nanoTime();

        navData = clientNavDataBuilder.build(level, min, max);

        var scanMs = (System.nanoTime() - scanStart) / 1_000_000.0;

        var deriveStart = System.nanoTime();

        var baseMesh = NavMeshDeriver.derive(navData.snapshot(), 0, 1);

        var deriveMs = (System.nanoTime() - deriveStart) / 1_000_000.0;

        clientNavMeshRenderer.setSurfaces(baseMesh.surfaces());

        MineCrpg.LOGGER.info(
            "Nav geometry built: {} base surfaces, {} directed connections, scan={}ms baseDerive={}ms",
            baseMesh.surfaces().getAllSurfaces().size(),
            baseMesh.adjacency().size(),
            scanMs, deriveMs
        );
    }

    public void onWorldLeave() {
        sessionState.deactivate();

        cameraInputHandler.resetMouseRotation();

        cameraSystem.onWorldLeave();

        CombatHudStore.clear();

        NpcAnimationClient.clear();


        CharacterSyncStore.clear();

        ManagedInventoryStore.clear();

        mouseTargetingHandler.clear();

        navData = null;

        clientNavMeshRenderer.clear();

        pathfindingHandler.clear();

        movementHandler.clear();

        interactionHandler.clear();
    }
}
