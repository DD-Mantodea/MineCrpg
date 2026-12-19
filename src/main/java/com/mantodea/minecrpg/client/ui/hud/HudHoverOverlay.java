package com.mantodea.minecrpg.client.ui.hud;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Draws control-local hover function hints. Controls still decide their own
 * text, cursor and anchor; this layer only renders the text box.
 */
public final class HudHoverOverlay implements ModularHudLayer {
    public static final HudHoverOverlay INSTANCE = new HudHoverOverlay();

    private HudHoverOverlay() {}

    @Override
    public ModularUI getModularUI() {
        return null;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return;

        var guiX = HudInteraction.toGuiX(minecraft);
        var guiY = HudInteraction.toGuiY(minecraft);
        var hint = HudInteraction.findHoverHint(guiX, guiY);

        if (hint == null || hint.text() == null || hint.text().isBlank())
            return;

        var font = minecraft.font;
        var width = font.width(hint.text()) + 8;
        var height = font.lineHeight + 6;
        var screenWidth = minecraft.getWindow().getGuiScaledWidth();
        var screenHeight = minecraft.getWindow().getGuiScaledHeight();
        var left = Math.max(4, Math.min(hint.anchorX(), screenWidth - width - 4));
        var top = Math.max(4, Math.min(hint.anchorY(), screenHeight - height - 4));

        graphics.fill(left, top, left + width, top + height, 0xDD1B1414);
        graphics.fill(left, top, left + width, top + 1, 0xFF8A6A4A);
        graphics.fill(left, top + height - 1, left + width, top + height, 0xFF8A6A4A);
        graphics.drawString(font, hint.text(), left + 4, top + 3, 0xFFF3E3B6, false);
    }
}
