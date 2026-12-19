package com.mantodea.minecrpg.client.ui.character;

import java.util.List;

import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;
import com.mantodea.minecrpg.inventory.network.ManagedInventoryNetwork;

import net.minecraft.client.Minecraft;

public final class CharacterInventoryMenuController {
    private CharacterInventoryMenuController() {}

    public static void open(int slot, ContextMenuElement menu) {
        if (menu == null)
            return;

        var entries = List.of(
            new ContextMenuElement.Entry(
                Localization.string("minecrpg.menu.drop"),
                () -> ManagedInventoryNetwork.requestDrop(slot)
            )
        );
        var menuWidth = ContextMenuElement.widthFor(entries);
        var menuHeight = ContextMenuElement.heightFor(entries);
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        var mouseX = minecraft.mouseHandler.xpos() / Math.max(1, window.getScreenWidth()) * window.getGuiScaledWidth();
        var mouseY = minecraft.mouseHandler.ypos() / Math.max(1, window.getScreenHeight()) * window.getGuiScaledHeight();
        var x = (float) (mouseX - CharacterPanelDragController.panelLeft());
        var y = (float) (mouseY - CharacterPanelDragController.panelTop());
        x = Math.max(4, Math.min(x, CharacterPanelDragController.PANEL_WIDTH - menuWidth - 4));
        y = Math.max(4, Math.min(y, CharacterPanelDragController.PANEL_HEIGHT - menuHeight - 4));
        menu.showAt(x, y, entries);
    }
}
