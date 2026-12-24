package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.client.debug.ClientDebugConfig;
import com.mantodea.minecrpg.client.debug.ClientDebugState;
import com.mantodea.minecrpg.client.input.DebugWindowKeyMappings;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientWorldHandler {
    private final ClientRuntime runtime;

    private final ClientCameraViewController cameraViewController;

    private final ClientNavWorldInitializer navWorldInitializer;

    private ClientLevel currentLevel;

    private boolean navReady;

    private boolean navBuilding;

    public ClientWorldHandler(ClientRuntime runtime) {
        this.runtime = runtime;

        cameraViewController = new ClientCameraViewController();

        navWorldInitializer = new ClientNavWorldInitializer(runtime);

        NeoForge.EVENT_BUS.register(this);
    }

    private void ensureMouseCursorVisible() {
        var mouseHandler = Minecraft.getInstance().mouseHandler;

        if (mouseHandler.isMouseGrabbed())
            mouseHandler.releaseMouse();
    }

    private Vec3 getPlayerFocusPosition(Player player) {
        return player.position().add(0, player.getBbHeight() * 0.75, 0);
    }

    @SubscribeEvent
    public void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        cameraViewController.activate();
    }

    @SubscribeEvent
    public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        cameraViewController.deactivate();

        runtime.onWorldLeave();

        currentLevel = null;
        navReady = false;
        navBuilding = false;
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();

        var level = minecraft.level;

        cameraViewController.enforceThirdPerson();

        if (level == null || minecraft.player == null)
            return;

        if (minecraft.screen == null) {
            ensureMouseCursorVisible();

            while (DebugWindowKeyMappings.TOGGLE_DEBUG_WINDOW.consumeClick()) {
                ClientDebugState.windowOpen = !ClientDebugState.windowOpen;
                ClientDebugConfig.save();
            }
        }

        if (currentLevel == null) {
            runtime.getCameraSystem().onWorldJoin(
                getPlayerFocusPosition(minecraft.player)
            );

            runtime.getCameraSystem().followEntity(minecraft.player);

            cameraViewController.activate();

            runtime.getSessionState().activate();

            currentLevel = level;
            navReady = false;

            return;
        }

        if (currentLevel != level) {
            runtime.getCameraSystem().onDimensionChange(
                getPlayerFocusPosition(minecraft.player)
            );

            currentLevel = level;
            navReady = false;
            navBuilding = false;
            runtime.clearNavData();
            return;
        }

        if (navBuilding) {
            if (runtime.tickNavMeshBuild()) {
                navBuilding = false;
                navReady = true;
            }
            return;
        }

        if (!navReady && navWorldInitializer.isReady(level, minecraft.player)) {
            navWorldInitializer.initialize(level, minecraft.player);
            navBuilding = true;
        }
    }
}
