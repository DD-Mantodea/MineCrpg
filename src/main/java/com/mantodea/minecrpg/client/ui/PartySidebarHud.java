package com.mantodea.minecrpg.client.ui;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.utils.XmlUtils;
import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.resources.ResourceLocation;

public final class PartySidebarHud implements ModularHudLayer {
    public static final PartySidebarHud INSTANCE = new PartySidebarHud();

    private ModularUI modularUI;

    private PartySidebarHud() {}

    public static void reload() {
        if (INSTANCE.modularUI != null)
            INSTANCE.modularUI.onRemoved();

        INSTANCE.modularUI = null;
    }

    @Override
    public ModularUI getModularUI() {
        if (modularUI != null)
            return modularUI;

        var xml = XmlUtils.loadXml(ResourceLocation.fromNamespaceAndPath(
            MineCrpg.MODID,
            "ui/party_sidebar.xml"
        ));

        if (xml == null) {
            MineCrpg.LOGGER.error("Missing party sidebar UI XML: assets/minecrpg/ui/party_sidebar.xml");
            return null;
        }

        try {
            modularUI = ModularUI.of(UI.of(xml));
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to build party sidebar UI", exception);

            return null;
        }

        return modularUI;
    }
}
