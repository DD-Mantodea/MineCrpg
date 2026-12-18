package com.mantodea.minecrpg.client.ui.combat;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.ui.hud.HudInputTarget;

import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Bottom combat action bar. Layout matches the reviewed XML pixel for pixel.
 */
public final class ActionBarHud implements ModularHudLayer, HudInputTarget {
    public static final ActionBarHud INSTANCE = new ActionBarHud();

    private static final int BAR_WIDTH = 381;

    private static final int BAR_HEIGHT = 70;

    private ModularUI modularUI;

    private UIElement root;

    private UIElement bar;

    private int lastGuiWidth = -1;

    private int lastGuiHeight = -1;

    private ActionBarHud() {}

    @Override
    public boolean isVisible() {
        return bar != null;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        return bar != null && bar.isMouseOver((float) guiX, (float) guiY);
    }

    @Override
    public boolean mouseClicked(double guiX, double guiY, int button) {
        return true;
    }

    @Override
    public boolean mouseReleased(double guiX, double guiY, int button) {
        return true;
    }

    @Override
    public boolean mouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        return true;
    }

    public static void reload() {
        if (INSTANCE.modularUI != null)
            INSTANCE.modularUI.onRemoved();

        INSTANCE.modularUI = null;
        INSTANCE.root = null;
        INSTANCE.bar = null;
        INSTANCE.lastGuiWidth = -1;
        INSTANCE.lastGuiHeight = -1;
    }

    @Override
    public ModularUI getModularUI() {
        if (modularUI != null)
            return modularUI;

        var root = new UIElement();
        root.layout(layout -> layout
            .widthPercent(100)
            .heightPercent(100)
        );

        var bar = new UIElement();
        bar.setId("action-bar");
        bar.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(0)
            .width(BAR_WIDTH)
            .height(BAR_HEIGHT)
        );

        bar.addChild(texture("portrait-background", 5, 6, 59, 59,
            "minecrpg:textures/gui/actions/portrait_background.png"));
        bar.addChild(texture("movement-background", 317, 6, 59, 59,
            "minecrpg:textures/gui/actions/movement_background.png"));
        bar.addChild(texture("action-bar-background", 0, 0, 381, 70,
            "minecrpg:textures/gui/actions/actions_background.png"));
        bar.addChild(texture("end-turn", 331, 20, 31, 31,
            "minecrpg:textures/gui/actions/orb_end_turn.png"));

        bar.addChild(region("slot-portrait", 4, 5, 58, 60));
        bar.addChild(region("slot-resource-major", 68, 6, 22, 24));
        bar.addChild(region("slot-resource-minor", 68, 35, 22, 26));

        for (var row = 0; row < 2; row++) {
            for (var column = 0; column < 6; column++) {
                bar.addChild(region(
                    "slot-action-" + (row * 6 + column),
                    109 + column * 23,
                    20 + row * 25,
                    18,
                    20
                ));
            }
        }

        for (var row = 0; row < 2; row++) {
            for (var column = 0; column < 2; column++) {
                bar.addChild(region(
                    "slot-extra-" + (row * 2 + column),
                    266 + column * 23,
                    20 + row * 25,
                    18,
                    20
                ));
            }
        }

        bar.addChild(region("slot-end-turn", 332, 4, 36, 62));

        root.addChild(bar);
        root.setDisplay(true);

        this.root = root;
        this.bar = bar;
        this.modularUI = ModularUI.of(UI.of(root));
        MineCrpg.LOGGER.info("[MineCrpg-ActionBar] Java UI built");
        return modularUI;
    }

    private static UIElement texture(
        String id,
        float left,
        float top,
        float width,
        float height,
        String texture
    ) {
        var element = region(id, left, top, width, height);
        element.style(style -> style.background(SpriteTexture.of(texture)));
        return element;
    }

    private static UIElement region(String id, float left, float top, float width, float height) {
        var element = new UIElement();
        element.setId(id);
        element.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(left)
            .top(top)
            .width(width)
            .height(height)
        );
        return element;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var ui = getModularUI();

        if (ui == null)
            return;

        validModularUI(ui);
        snapToIntegerPixels();
        root.setDisplay(true);
        ModularHudLayer.super.render(graphics, deltaTracker);
    }

    private void snapToIntegerPixels() {
        if (bar == null)
            return;

        var window = Minecraft.getInstance().getWindow();
        var guiWidth = window.getGuiScaledWidth();
        var guiHeight = window.getGuiScaledHeight();

        if (guiWidth == lastGuiWidth && guiHeight == lastGuiHeight)
            return;

        lastGuiWidth = guiWidth;
        lastGuiHeight = guiHeight;

        var left = Math.max(0, (guiWidth - BAR_WIDTH) / 2);
        var top = Math.max(0, guiHeight - BAR_HEIGHT - 4);
        bar.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(left)
            .top(top)
            .width(BAR_WIDTH)
            .height(BAR_HEIGHT)
        );
    }
}
