package com.mantodea.minecrpg.client.ui.hud;

import java.util.ArrayList;
import java.util.List;

import com.mantodea.minecrpg.client.input.HoverCursor;

import net.minecraft.client.Minecraft;

/**
 * Central HUD hit-testing and input routing. World-targeting and camera code
 * only query this class; individual HUD layers cannot forget their own guard.
 */
public final class HudInteraction {
    private static final List<HudInputTarget> TARGETS = new ArrayList<>();

    private static HudInputTarget activeTarget;

    private HudInteraction() {}

    public static void register(HudInputTarget target) {
        if (target != null && !TARGETS.contains(target))
            TARGETS.add(target);
    }

    public static boolean isMouseOverHud() {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return false;

        var guiX = toGuiX(minecraft);
        var guiY = toGuiY(minecraft);

        for (var target : TARGETS) {
            if (target.isVisible() && target.isMouseOver(guiX, guiY))
                return true;
        }

        return false;
    }

    public static boolean dispatchMousePressed(double guiX, double guiY, int button) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return false;

        var target = findTarget(guiX, guiY);

        if (target == null) {
            for (var candidate : TARGETS) {
                if (candidate.isVisible())
                    candidate.onOutsideClick();
            }

            return false;
        }

        activeTarget = target;
        target.mouseClicked(guiX, guiY, button);
        return true;
    }

    public static boolean dispatchMouseReleased(double guiX, double guiY, int button) {
        if (activeTarget == null)
            return false;

        var target = activeTarget;
        activeTarget = null;
        target.mouseReleased(guiX, guiY, button);
        return true;
    }

    public static boolean dispatchMouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        var target = findTarget(guiX, guiY);

        if (target == null)
            return false;

        target.mouseScrolled(guiX, guiY, deltaX, deltaY);
        return true;
    }

    public static HoverHint findHoverHint(double guiX, double guiY) {
        var target = findTarget(guiX, guiY);
        return target == null ? null : target.hoverHint(guiX, guiY);
    }

    public static HoverCursor findHoverCursor(double guiX, double guiY) {
        var target = findTarget(guiX, guiY);
        return target == null ? null : target.hoverCursor(guiX, guiY);
    }

    private static HudInputTarget findTarget(double guiX, double guiY) {
        // Later-registered targets are drawn above earlier ones.
        for (var index = TARGETS.size() - 1; index >= 0; index--) {
            var target = TARGETS.get(index);

            if (target.isVisible() && target.isMouseOver(guiX, guiY))
                return target;
        }

        return null;
    }

    public static double toGuiX(Minecraft minecraft) {
        var window = minecraft.getWindow();

        return minecraft.mouseHandler.xpos()
            * window.getGuiScaledWidth()
            / Math.max(1, window.getScreenWidth());
    }

    public static double toGuiY(Minecraft minecraft) {
        var window = minecraft.getWindow();

        return minecraft.mouseHandler.ypos()
            * window.getGuiScaledHeight()
            / Math.max(1, window.getScreenHeight());
    }
}
