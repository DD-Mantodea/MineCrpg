package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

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

    private static final float ROTATION_SPEED = 90.0f;

    private static final float MOUSE_ROTATION_SENSITIVITY = 0.25f;

    private boolean rotatingWithMouse;

    private double lastMouseX;

    private double lastMouseY;

    private final ClientRuntime runtime;

    public CameraInputHandler(ClientRuntime runtime) {
        this.runtime = runtime;

        NeoForge.EVENT_BUS.register(this);
    }

    public void resetMouseRotation() {
        rotatingWithMouse = false;
    }

    private void suppressVanillaRotationKeys(Minecraft minecraft) {
        var dropKey = minecraft.options.keyDrop;

        var inventoryKey = minecraft.options.keyInventory;

        dropKey.setDown(false);
        inventoryKey.setDown(false);

        while (dropKey.consumeClick()) {
        }

        while (inventoryKey.consumeClick()) {
        }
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

        controller.zoom(TICK_DELTA_TIME);

        if (minecraft.player == null) {
            state.setVelocity(Vec3.ZERO);

            return;
        }

        if (minecraft.screen != null) {
            rotatingWithMouse = false;

            controller.move(0, 0, TICK_DELTA_TIME);

            return;
        }

        if (minecraft.level == null) {
            resetMouseRotation();

            return;
        }

        while (CameraKeyMappings.RESET_ZOOM.consumeClick())
            controller.resetZoom();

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

        var window = minecraft.getWindow().getWindow();

        var rotateLeft = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_Q) == GLFW.GLFW_PRESS;

        var rotateRight = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_E) == GLFW.GLFW_PRESS;

        var rotationDirection = (rotateLeft ? 1.0f : 0.0f) - (rotateRight ? 1.0f : 0.0f);

        if (rotationDirection != 0.0f) 
            controller.rotate(rotationDirection * ROTATION_SPEED * TICK_DELTA_TIME);

        if (rotatingWithMouse) {
            var currentMouseX = minecraft.mouseHandler.xpos();
            var currentMouseY = minecraft.mouseHandler.ypos();

            var deltaX = currentMouseX - lastMouseX;
            var deltaY = currentMouseY - lastMouseY;

            controller.rotate(
                (float) (-deltaX * MOUSE_ROTATION_SENSITIVITY)
            );

            controller.adjustPitch(
                (float) (deltaY * MOUSE_ROTATION_SENSITIVITY)
            );

            lastMouseX = currentMouseX;
            lastMouseY = currentMouseY;
        }

        controller.move(forward, right, TICK_DELTA_TIME);

        suppressVanillaRotationKeys(minecraft);
    }

    @SubscribeEvent
    public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!runtime.getCameraSystem().hasWorld())
            return;

        if (Minecraft.getInstance().screen != null)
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
    public void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE)
            return;

        var minecraft = Minecraft.getInstance();

        if (event.getAction() == GLFW.GLFW_RELEASE) {
            rotatingWithMouse = false;

            return;
        }

        if (event.getAction() != GLFW.GLFW_PRESS)
            return;

        if (minecraft.level == null || minecraft.screen != null)
            return;

        if (runtime.getCameraSystem().getState().isEmpty())
            return;

        rotatingWithMouse = true;

        lastMouseX = minecraft.mouseHandler.xpos();
        lastMouseY = minecraft.mouseHandler.ypos();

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

    @SubscribeEvent 
    public void onKeyInput(InputEvent.Key event) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.screen != null)
            return;

        if (runtime.getCameraSystem().getState().isEmpty())
            return;

        var key = event.getKey();

        if (key != GLFW.GLFW_KEY_Q && key != GLFW.GLFW_KEY_E)
            return;

        suppressVanillaRotationKeys(minecraft);
    }
}
