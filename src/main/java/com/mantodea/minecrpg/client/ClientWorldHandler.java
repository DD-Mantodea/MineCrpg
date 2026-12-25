package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.ModState;
import com.mantodea.minecrpg.client.debug.ClientDebugConfig;
import com.mantodea.minecrpg.client.debug.ClientDebugState;
import com.mantodea.minecrpg.client.input.DebugWindowKeyMappings;
import com.mantodea.minecrpg.client.input.ModToggleKeyMappings;
import com.mantodea.minecrpg.client.targeting.TargetMode;
import com.mantodea.minecrpg.network.ModTogglePayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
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

    private boolean modActive = ModState.isEnabled();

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

    private void toggleMod() {
        var next = !ModState.isEnabled();
        ModState.setEnabled(next);
        PacketDistributor.sendToServer(new ModTogglePayload(next));
        var minecraft = Minecraft.getInstance();

        if (!next) {
            TargetMode.cancel();
            cameraViewController.deactivate();
            runtime.onWorldLeave();
            currentLevel = null;
            navReady = false;
            navBuilding = false;

            if (minecraft.player != null) {
                var player = minecraft.player;
                var yaw = player.getYRot();
                player.setXRot(0.0F);
                player.xRotO = 0.0F;
                player.setYHeadRot(yaw);
                player.yHeadRotO = yaw;
                player.yBodyRot = yaw;
                player.yBodyRotO = yaw;
            }

            if (minecraft.screen == null && !minecraft.mouseHandler.isMouseGrabbed())
                minecraft.mouseHandler.grabMouse();

            if (minecraft.player != null)
                minecraft.player.displayClientMessage(Component.literal("MineCrpg: 原版模式"), true);
        } else {
            currentLevel = null;
            if (minecraft.player != null)
                minecraft.player.displayClientMessage(Component.literal("MineCrpg: 已启用"), true);
        }

        modActive = next;
    }

    @SubscribeEvent
    public void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        if (ModState.isEnabled())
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
        while (ModToggleKeyMappings.TOGGLE_MOD.consumeClick())
            toggleMod();

        if (!ModState.isEnabled())
            return;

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
