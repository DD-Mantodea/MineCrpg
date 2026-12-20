package com.mantodea.minecrpg.client.ui.hud;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;

import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * LDLib2 hover overlay. It is rendered by the framework's final overlay pass
 * after all HUD layers; its UI tree, layout, text and background all use
 * LDLib2 elements instead of direct GuiGraphics drawing.
 */
public final class HudHoverOverlay implements ModularHudLayer {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
        "minecrpg",
        "textures/gui/character/context_menu.png"
    );

    public static final HudHoverOverlay INSTANCE = new HudHoverOverlay();

    private final UIElement root = new UIElement();

    private final UIElement box = new UIElement();

    private final Label label = new Label();

    private final ModularUI modularUI;

    private String currentText;

    private int currentLeft;

    private int currentTop;

    private int currentWidth;

    private int currentHeight;

    private HudHoverOverlay() {
        root.layout(layout -> layout
            .widthPercent(100)
            .heightPercent(100)
        );
        root.setAllowHitTest(false);

        box.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(0)
            .width(0)
            .height(0)
        );
        box.style(style -> style.background(
            SpriteTexture.of(BACKGROUND).setBorder(6)
        ));
        box.setAllowHitTest(false);
        box.setDisplay(false);

        label.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(4)
            .top(3)
            .width(0)
            .height(0)
        );
        label.textStyle(style -> style
            .textColor(0xFFF3E3B6)
            .textShadow(false)
            .fontSize(9.0F)
            .textAlignHorizontal(Horizontal.CENTER)
            .textAlignVertical(Vertical.CENTER)
        );
        label.setAllowHitTest(false);

        box.addChild(label);
        root.addChild(box);
        modularUI = ModularUI.of(UI.of(root));
    }

    @Override
    public ModularUI getModularUI() {
        return modularUI;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null) {
            box.setDisplay(false);
            return;
        }

        var guiX = HudInteraction.toGuiX(minecraft);
        var guiY = HudInteraction.toGuiY(minecraft);
        var hint = HudInteraction.findHoverHint(guiX, guiY);

        if (hint == null || hint.text() == null || hint.text().isBlank()) {
            box.setDisplay(false);
            return;
        }

        updateHint(minecraft, hint);
        ModularHudLayer.super.render(graphics, deltaTracker);
    }

    private void updateHint(Minecraft minecraft, HoverHint hint) {
        var font = minecraft.font;
        var width = font.width(hint.text()) + 24;
        var height = 23;
        var screenWidth = minecraft.getWindow().getGuiScaledWidth();
        var screenHeight = minecraft.getWindow().getGuiScaledHeight();
        var left = hint.controlLeft();
        var top = hint.controlTop();

        switch (hint.placement()) {
            case ABOVE -> {
                left = hint.controlLeft() + (hint.controlWidth() - width) / 2;
                top = hint.controlTop() - height - 4;
            }
            case BELOW -> {
                left = hint.controlLeft() + (hint.controlWidth() - width) / 2;
                top = hint.controlTop() + hint.controlHeight() + 4;
            }
            case LEFT -> {
                left = hint.controlLeft() - width - 4;
                top = hint.controlTop() + (hint.controlHeight() - height) / 2;
            }
            case RIGHT -> {
                left = hint.controlLeft() + hint.controlWidth() + 4;
                top = hint.controlTop() + (hint.controlHeight() - height) / 2;
            }
            case TOP_RIGHT -> {
                left = hint.controlLeft() + hint.controlWidth() + 4;
                top = hint.controlTop() - height - 4;
            }
        }

        left = Math.max(4, Math.min(left, screenWidth - width - 4));
        top = Math.max(4, Math.min(top, screenHeight - height - 4));

        if (!hint.text().equals(currentText)
            || left != currentLeft
            || top != currentTop
            || width != currentWidth
            || height != currentHeight) {
            currentText = hint.text();
            currentLeft = left;
            currentTop = top;
            currentWidth = width;
            currentHeight = height;

            label.setText(currentText, false);
            var finalLeft = left;
            var finalTop = top;
            var finalWidth = width;
            var finalHeight = height;
            box.layout(layout -> layout
                .left(finalLeft)
                .top(finalTop)
                .width(finalWidth)
                .height(finalHeight)
            );
            label.layout(layout -> layout
                .left(12)
                .top(6)
                .width(Math.max(0, finalWidth - 24))
                .height(Math.max(0, finalHeight - 12))
            );
        }

        box.setDisplay(true);
    }
}
