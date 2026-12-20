package com.mantodea.minecrpg.client.ui.component;

import java.util.List;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.client.Minecraft;

/**
 * Generic placement API for a context menu inside a parent panel or at the
 * current mouse position. Rulesets provide the entries; this class only
 * clamps and places the menu.
 */
public final class ContextMenuController {
    private ContextMenuController() {}

    public static void openAt(
        UIElement parent,
        ContextMenuElement menu,
        float localX,
        float localY,
        List<ContextMenuElement.Entry> entries
    ) {
        if (menu == null || entries == null || entries.isEmpty())
            return;

        var menuWidth = ContextMenuElement.widthFor(entries);
        var menuHeight = ContextMenuElement.heightFor(entries);
        var parentWidth = parent == null ? 0 : parent.getSizeWidth();
        var parentHeight = parent == null ? 0 : parent.getSizeHeight();
        var x = localX;
        var y = localY;

        if (parentWidth > 0)
            x = Math.max(4, Math.min(x, parentWidth - menuWidth - 4));
        if (parentHeight > 0)
            y = Math.max(4, Math.min(y, parentHeight - menuHeight - 4));

        menu.showAt(x, y, entries);
    }

    public static void openAtMouse(
        UIElement parent,
        ContextMenuElement menu,
        List<ContextMenuElement.Entry> entries
    ) {
        if (menu == null || entries == null || entries.isEmpty())
            return;

        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        var mouseX = minecraft.mouseHandler.xpos()
            * window.getGuiScaledWidth()
            / Math.max(1, window.getScreenWidth());
        var mouseY = minecraft.mouseHandler.ypos()
            * window.getGuiScaledHeight()
            / Math.max(1, window.getScreenHeight());
        var localX = parent == null ? mouseX : mouseX - parent.getPositionX();
        var localY = parent == null ? mouseY : mouseY - parent.getPositionY();

        openAt(parent, menu, (float) localX, (float) localY, entries);
    }
}
