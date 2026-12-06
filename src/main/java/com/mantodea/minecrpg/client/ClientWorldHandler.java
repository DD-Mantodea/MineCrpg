package com.mantodea.minecrpg.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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

    @SubscribeEvent 
    public void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        var minecraft = Minecraft.getInstance();

        var level = minecraft.level;

        if (level == null)
            return;

        if (currentLevel == level && runtime.getCameraSystem().hasWorld())
            return;

        runtime.getCameraSystem().onWorldJoin(event.getPlayer().position());

        activateCameraView();

        currentLevel = level;
    }

    @SubscribeEvent 
    public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        deactivateCameraView();
        
        runtime.getCameraSystem().onWorldLeave();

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

        if (currentLevel == null) {
            runtime.getCameraSystem().onWorldJoin(minecraft.player.position());

            activateCameraView();

            currentLevel = level;

            return;
        }

        if (currentLevel != level) {
            runtime.getCameraSystem().onDimensionChange(minecraft.player.position());

            currentLevel = level;
        }


    }
}
