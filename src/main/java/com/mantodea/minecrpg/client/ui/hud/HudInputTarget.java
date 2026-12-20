package com.mantodea.minecrpg.client.ui.hud;

import com.mantodea.minecrpg.client.input.HoverCursor;





public interface HudInputTarget {
    boolean isVisible();

    boolean isMouseOver(double guiX, double guiY);

    default boolean mouseClicked(double guiX, double guiY, int button) {
        return false;
    }

    default boolean mouseReleased(double guiX, double guiY, int button) {
        return false;
    }

    default boolean mouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        return false;
    }

    default void onOutsideClick() {}

    default HoverHint hoverHint(double guiX, double guiY) {
        return null;
    }

    default HoverCursor hoverCursor(double guiX, double guiY) {
        return null;
    }
}
