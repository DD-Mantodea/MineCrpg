package com.mantodea.minecrpg.client.input;

import com.mantodea.minecrpg.camera.CameraState;
import com.mantodea.minecrpg.client.ClientRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;

public class CameraInputHandler {
    private static final float TICK_DELTA_TIME  = 1.0f / 20.0f;

    private static final float ZOOM_STEP = 2.0f;

    private final ClientRuntime runtime;

    public CameraInputHandler(ClientRuntime runtime) {
        this.runtime = runtime;

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();

        if (!runtime.getCameraSystem().hasWorld())
            return;

        var controller = runtime.getCameraSystem()
            .getController()
            .orElse(null);

        if (controller == null)
            return;

        var state = controller.getState();

        state.beginTick();

        if (minecraft.player == null) {
            state.setVelocity(Vec3.ZERO);

            return;
        }

        if (minecraft.screen != null) {
            controller.move(0, 0, TICK_DELTA_TIME);

            return;
        }

        while (CameraKeyMappings.RESET_ZOOM.consumeClick())
            controller.resetZoom();

        runtime.getCameraSystem()
            .getState()
            .ifPresent(CameraState::beginTick);

        var options = minecraft.options;

        var forward = 0.0f;

        var right = 0.0f;

        if (options.keyUp.isDown())
            forward += 1.0f;

        if (options.keyDown.isDown())
            forward -= 1.0f;

        if (options.keyRight.isDown())
            right += 1.0f;

        if (options.keyLeft.isDown())
            right -= 1.0f;

        if (controller != null)
            controller.move(forward, right, TICK_DELTA_TIME);
    }

    @SubscribeEvent
    public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!runtime.getCameraSystem().hasWorld())
            return;

        if (event.getScrollDeltaY() == 0.0)
            return;

        runtime.getCameraSystem()
            .getController()
            .ifPresent(controller -> 
                controller.adjustZoom(
                    (float) (-event.getScrollDeltaY() * ZOOM_STEP)
                )
            );

        event.setCanceled(true);
    }

    @SubscribeEvent 
    public void onMovementInputUpdate(MovementInputUpdateEvent event) {
        var minecraft = Minecraft.getInstance();

        if (!runtime.getCameraSystem().hasWorld())
            return;

        if (event.getEntity() != minecraft.player)
            return;

        var input = event.getInput();

        input.forwardImpulse = 0.0f;
        input.leftImpulse = 0.0f;

        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
    }
}
