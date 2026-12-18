package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.Minecraft;

/**
 * Switches the OS cursor to a hand while the world hover target is
 * interactable, and restores the default arrow otherwise.
 */
public final class CursorShapeController {
    private static long handCursor;

    private static long arrowCursor;

    private static long activeCursor;

    private CursorShapeController() {}

    public static void setHand(boolean hand) {
        var window = Minecraft.getInstance().getWindow().getWindow();

        if (handCursor == 0)
            handCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_HAND_CURSOR);

        if (arrowCursor == 0)
            arrowCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_ARROW_CURSOR);

        var desired = hand ? handCursor : arrowCursor;

        if (desired == 0 || desired == activeCursor)
            return;

        GLFW.glfwSetCursor(window, desired);
        activeCursor = desired;
    }
}
