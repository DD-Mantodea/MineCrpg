package com.mantodea.xteamy.ruleset.client.ui;

import java.util.List;

import com.mantodea.minecrpg.client.ui.component.ContextMenuController;
import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;
import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.inventory.network.ManagedInventoryNetwork;

public final class CharacterInventoryMenuController {
    private CharacterInventoryMenuController() {}

    public static void open(int slot, ContextMenuElement menu) {
        if (menu == null)
            return;

        var entries = List.of(
            new ContextMenuElement.Entry(
                Localization.string("minecrpg.menu.drop"),
                Localization.string("minecrpg.hover.menu_drop"),
                () -> ManagedInventoryNetwork.requestDrop(slot)
            )
        );

        ContextMenuController.openAtMouse(menu.getParent(), menu, entries);
    }
}
