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

    private static long notAllowedCursor;

    private static long crosshairCursor;

    public static void setHand(boolean hand) {
        set(hand ? HoverCursor.HAND : HoverCursor.DEFAULT);
    }

    public static void set(HoverCursor cursor) {
        var window = Minecraft.getInstance().getWindow().getWindow();

        if (handCursor == 0)
            handCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_HAND_CURSOR);

        if (arrowCursor == 0)
            arrowCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_ARROW_CURSOR);

        if (notAllowedCursor == 0)
            notAllowedCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_NOT_ALLOWED_CURSOR);

        if (crosshairCursor == 0)
            crosshairCursor = GLFW.glfwCreateStandardCursor(GLFW.GLFW_CROSSHAIR_CURSOR);

        var desired = switch (cursor == null ? HoverCursor.DEFAULT : cursor) {
            case HAND -> handCursor;
            case NOT_ALLOWED -> notAllowedCursor != 0 ? notAllowedCursor : arrowCursor;
            case CROSSHAIR -> crosshairCursor != 0 ? crosshairCursor : arrowCursor;
            case DEFAULT -> arrowCursor;
        };

        if (desired == 0 || desired == activeCursor)
            return;

        GLFW.glfwSetCursor(window, desired);
        activeCursor = desired;
    }
}
