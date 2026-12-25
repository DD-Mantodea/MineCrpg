package com.mantodea.minecrpg.client.ui.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;





public final class HudLayerGroup implements LayeredDraw.Layer {
    public static final HudLayerGroup INSTANCE = new HudLayerGroup();

    private HudLayerGroup() {}

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        for (var layer : HudLayerRegistry.layers())
            layer.render(graphics, deltaTracker);
    }
}
