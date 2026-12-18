package com.mantodea.minecrpg.client.ui.character;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.client.Minecraft;

public final class CharacterPanelDragController {
    public static final int PANEL_WIDTH = 540;

    public static final int PANEL_HEIGHT = 360;

    private static final int DRAG_HANDLE_WIDTH = PANEL_WIDTH;

    private static final int DRAG_HANDLE_HEIGHT = 18;

    private static float panelLeft = -1;

    private static float panelTop = -1;

    private static boolean dragging;

    private static UIElement activePanel;

    private CharacterPanelDragController() {}

    public static void ensurePosition(int guiWidth, int guiHeight) {
        if (panelLeft < 0)
            panelLeft = Math.max(0, (guiWidth - PANEL_WIDTH) / 2.0f);
        if (panelTop < 0)
            panelTop = Math.max(0, (guiHeight - PANEL_HEIGHT) / 2.0f);
    }

    public static float panelLeft() {
        return panelLeft;
    }

    public static float panelTop() {
        return panelTop;
    }

    public static void attach(UIElement panel) {
        activePanel = panel;
    }

    public static boolean isDragHandle(double guiX, double guiY) {
        var left = panelLeft + (PANEL_WIDTH - DRAG_HANDLE_WIDTH) / 2.0f;
        var right = left + DRAG_HANDLE_WIDTH;
        return guiX >= left && guiX <= right
            && guiY >= panelTop && guiY <= panelTop + DRAG_HANDLE_HEIGHT;
    }

    public static boolean isDragging() {
        return dragging;
    }

    public static void setDragging(boolean value) {
        dragging = value;
    }

    public static void move(double dx, double dy) {
        if (activePanel == null)
            return;

        var minecraft = Minecraft.getInstance();
        panelLeft += (float) dx;
        panelTop += (float) dy;
        panelLeft = Math.max(0, Math.min(panelLeft, minecraft.getWindow().getGuiScaledWidth() - PANEL_WIDTH));
        panelTop = Math.max(0, Math.min(panelTop, minecraft.getWindow().getGuiScaledHeight() - PANEL_HEIGHT));
        activePanel.layout(layout -> layout.left(panelLeft).top(panelTop));
    }
}
