package com.mantodea.minecrpg.client.ui.component;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

/**
 * Reusable drag-position state for an absolutely positioned UI panel.
 * Each panel owns its own controller instead of sharing static coordinates.
 */
public final class PanelDragController {
    private final int width;

    private final int height;

    private float left = -1;

    private float top = -1;

    public PanelDragController(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public void ensurePosition(int guiWidth, int guiHeight) {
        if (left < 0)
            left = Math.max(0, (guiWidth - width) / 2.0F);
        if (top < 0)
            top = Math.max(0, (guiHeight - height) / 2.0F);
    }

    public float left() {
        return left;
    }

    public float top() {
        return top;
    }

    public void sync(UIElement panel) {
        if (panel == null)
            return;

        left = panel.getLayoutX();
        top = panel.getLayoutY();
    }
}
