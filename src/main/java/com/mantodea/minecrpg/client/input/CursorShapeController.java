package com.mantodea.minecrpg.client.input;

import org.lwjgl.glfw.GLFW;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.client.Minecraft;





public final class CursorShapeController {
    private static long handCursor;

    private static long arrowCursor;

    private static long activeCursor;

    private CursorShapeController() {}

    private static long notAllowedCursor;

    private static long crosshairCursor;

    private static HoverCursor lastRequested;

    public static void setHand(boolean hand) {
        set(hand ? HoverCursor.HAND : HoverCursor.DEFAULT);
    }

    public static void set(HoverCursor cursor) {
        var normalized = cursor == null ? HoverCursor.DEFAULT : cursor;

        if (normalized != lastRequested) {
            lastRequested = normalized;
            var window = Minecraft.getInstance().getWindow().getWindow();
            MineCrpg.LOGGER.info(
                "[CursorDebug] request={} cursorMode={}",
                normalized,
                GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR)
            );
        }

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

        if (desired == 0) {
            MineCrpg.LOGGER.warn("[CursorDebug] failed to create cursor for {}", normalized);
            return;
        }

        if (desired == activeCursor)
            return;

        var previous = activeCursor;
        GLFW.glfwSetCursor(window, desired);
        activeCursor = desired;
        MineCrpg.LOGGER.info(
            "[CursorDebug] applied={} previous={} cursorMode={}",
            normalized,
            previous == 0 ? "none" : "other",
            GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR)
        );
    }
}
