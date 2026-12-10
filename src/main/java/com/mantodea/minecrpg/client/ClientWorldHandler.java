package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.client.navigation.ClientNavMeshBuilder;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshRenderer;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientWorldHandler {
    private final ClientRuntime runtime;

    private ClientLevel currentLevel;

    private CameraType previousCameraType;

    private boolean cameraViewActive;

    public ClientWorldHandler(ClientRuntime runtime) {
        this.runtime = runtime;

        NeoForge.EVENT_BUS.register(this);
    }

    private void activateCameraView() {
        if (cameraViewActive)
            return;

        var minecraft = Minecraft.getInstance();

        previousCameraType = minecraft.options.getCameraType();
        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);

        cameraViewActive = true;
    }

    private void deactivateCameraView() {
        if (!cameraViewActive)
            return;

        Minecraft.getInstance().options.setCameraType(previousCameraType);

        previousCameraType = null;
        cameraViewActive = false;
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
        activateCameraView();
    }

    @SubscribeEvent 
    public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        deactivateCameraView();
        
        runtime.onWorldLeave();

        currentLevel = null;
    }

    @SubscribeEvent 
    public void onClientTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();

        var level = minecraft.level;

        if (cameraViewActive && minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK)
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);

        if (level == null || minecraft.player == null)
            return;

        if (minecraft.screen == null)
            ensureMouseCursorVisible();

        if (currentLevel == null) {
            runtime.getCameraSystem().onWorldJoin(
                getPlayerFocusPosition(minecraft.player)
            );

            activateCameraView();

            var playerPosition = minecraft.player.blockPosition();

            var radius = 500;

            var minInclusive = new BlockPos(
                playerPosition.getX() - radius, 
                level.getMinBuildHeight(), 
                playerPosition.getZ() - radius
            );

            var maxExclusive = new BlockPos(
                playerPosition.getX() + radius, 
                level.getMaxBuildHeight(), 
                playerPosition.getZ() + radius
            );

            var settings = new ClientNavMeshBuilder.Settings(
                0.2,
                0.2,
                2,
                3,
                1,
                8,
                20,
                0.5,
                0,
                0,
                6,
                0.6f,
                0.2f
            );

            runtime.rebuildNavMesh(level, minInclusive, maxExclusive, settings);

            currentLevel = level;

            return;
        }

        if (currentLevel != level) {
            runtime.getCameraSystem().onDimensionChange(
                getPlayerFocusPosition(minecraft.player)
            );

            currentLevel = level;
        }
    }
}
