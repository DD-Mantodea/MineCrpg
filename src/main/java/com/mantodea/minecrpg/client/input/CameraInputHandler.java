package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import com.mantodea.minecrpg.camera.CameraMode;
import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.debug.ImGuiClient;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class CameraInputHandler {
    private static final float TICK_DELTA_TIME  = 1.0f / 20.0f;

    private static final float ZOOM_STEP = 2.0f;

    private static final float ROTATION_SPEED = 90.0f;

    private static final float MOUSE_ROTATION_SENSITIVITY = 0.25f;

    private boolean rotatingWithMouse;

    private double lastMouseX;

    private double lastMouseY;

    private double savedMouseX;

    private double savedMouseY;

    private final CameraSystem cameraSystem;

    public CameraInputHandler(CameraSystem cameraSystem) {
        this.cameraSystem = cameraSystem;

        NeoForge.EVENT_BUS.register(this);
    }

    public void resetMouseRotation() {
        if (!rotatingWithMouse)
            return;

        var minecraft = Minecraft.getInstance();

        var window = minecraft.getWindow().getWindow();

        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);

        GLFW.glfwSetCursorPos(window, savedMouseX, savedMouseY);

        rotatingWithMouse = false;
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled()) {
            resetMouseRotation();
            return;
        }

        var minecraft = Minecraft.getInstance();

        if (!cameraSystem.hasWorld())
            return;

        var controller = cameraSystem
            .getController()
            .orElse(null);

        if (controller == null)
            return;

        var state = controller.getState();

        state.beginTick();

        controller.zoom(TICK_DELTA_TIME);

        controller.updateFollow(TICK_DELTA_TIME);

        if (minecraft.player == null) {
            state.setVelocity(Vec3.ZERO);

            return;
        }

        if (minecraft.screen != null) {
            resetMouseRotation();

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

        if (state.getMode() == CameraMode.FOLLOW && (forward != 0.0f || right != 0.0f)) {
            state.releaseFollow();

            state.setVelocity(Vec3.ZERO);
        }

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
    }

    @SubscribeEvent
    public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        if (ImGuiClient.isMouseCaptured() || !cameraSystem.hasWorld())
            return;

        if (Minecraft.getInstance().screen != null)
            return;

        if (HudInteraction.isMouseOverHud())
            return;

        if (event.getScrollDeltaY() == 0.0)
            return;

        cameraSystem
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
        if (!com.mantodea.minecrpg.ModState.isEnabled()) {
            resetMouseRotation();
            return;
        }

        if (ImGuiClient.isMouseCaptured())
            return;

        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE)
            return;

        var minecraft = Minecraft.getInstance();

        if (event.getAction() == GLFW.GLFW_RELEASE) {
            resetMouseRotation();

            return;
        }

        if (event.getAction() != GLFW.GLFW_PRESS)
            return;

        if (minecraft.level == null || minecraft.screen != null)
            return;

        if (HudInteraction.isMouseOverHud())
            return;

        if (cameraSystem.getState().isEmpty())
            return;

        savedMouseX = minecraft.mouseHandler.xpos();
        savedMouseY = minecraft.mouseHandler.ypos();

        lastMouseX = savedMouseX;
        lastMouseY = savedMouseY;

        rotatingWithMouse = true;

        GLFW.glfwSetInputMode(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);

        event.setCanceled(true);
    }
}
