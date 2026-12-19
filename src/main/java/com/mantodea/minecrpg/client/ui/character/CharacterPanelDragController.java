package com.mantodea.minecrpg.client.ui.character;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

public final class CharacterPanelDragController {
    public static final int PANEL_WIDTH = 540;

    public static final int PANEL_HEIGHT = 360;

    private static float panelLeft = -1;

    private static float panelTop = -1;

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

    public static void sync(UIElement panel) {
        if (panel == null)
            return;

        panelLeft = panel.getLayoutX();
        panelTop = panel.getLayoutY();
    }
}
