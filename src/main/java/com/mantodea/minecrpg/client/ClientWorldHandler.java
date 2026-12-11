package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.navigation.ClientNavMeshBuilder;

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

            var radius = 100;

            var minInclusive = new BlockPos(
                playerPosition.getX() - radius, 
                playerPosition.getY() - 10, 
                playerPosition.getZ() - radius
            );

            var maxExclusive = new BlockPos(
                playerPosition.getX() + radius, 
                playerPosition.getY() + 10,
                playerPosition.getZ() + radius
            );

            var settings = new ClientNavMeshBuilder.Settings(
                0.1,
                0.2,
                2,
                5,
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

            try {
                runtime.rebuildNavMesh(level, minInclusive, maxExclusive, settings);
            } 
            catch (RuntimeException e) {
                MineCrpg.LOGGER.error("NavMesh build failed, will retry next tick", e);

                return;
            }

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
