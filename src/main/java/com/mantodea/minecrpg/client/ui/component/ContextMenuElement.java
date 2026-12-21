package com.mantodea.minecrpg.client.ui.component;

import java.util.List;

import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.client.Minecraft;

import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;

public final class ContextMenuElement extends UIElement {
    public static final int MIN_WIDTH = 96;

    private static final int TOP_PADDING = 6;

    private static final int BOTTOM_PADDING = 4;

    private static final int BORDER = 6;

    private static final int ROW_HEIGHT = 15;

    private Runnable onHidden;

    public ContextMenuElement() {
        layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
            .paddingTop(TOP_PADDING)
            .paddingBottom(BOTTOM_PADDING)
        );
        style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/context_menu.png")
                .setBorder(BORDER)
        ));
        setDisplay(false);
    }

    public static int widthFor(List<Entry> entries) {
        var maxTextWidth = 0;

        for (var entry : entries)
            maxTextWidth = Math.max(maxTextWidth, Minecraft.getInstance().font.width(entry.label()));

        return Math.max(MIN_WIDTH, maxTextWidth + 28);
    }

    public static int heightFor(List<Entry> entries) {
        return TOP_PADDING + BOTTOM_PADDING + entries.size() * (ROW_HEIGHT + 2);
    }

    public void showAt(float x, float y, List<Entry> entries) {
        clearAllChildren();
        setDisplay(true);

        var menuWidth = widthFor(entries);
        var menuHeight = heightFor(entries);

        layout(layout -> layout
            .left(x)
            .top(y)
            .width(menuWidth)
            .height(menuHeight)
        );

        for (var entry : entries) {
            var row = new UIElement();
            row.layout(layout -> layout
                .width(menuWidth - BORDER * 2)
                .height(ROW_HEIGHT)
                .marginTop(1)
                .alignItems(AlignItems.CENTER)
            );
            row.style(style -> style.background(new ColorRectTexture(0x00000000)));

            var label = new Label();
            label.setText(entry.label(), false);
            label.setAllowHitTest(false);
            label.layout(layout -> layout.width(menuWidth - BORDER * 2 - 8).height(ROW_HEIGHT));
            label.textStyle(style -> style
                .textAlignHorizontal(Horizontal.LEFT)
                .textAlignVertical(Vertical.CENTER)
                .textColor(0xFFE6D8B8)
            );
            row.addChild(label);

            row.addEventListener(UIEvents.MOUSE_ENTER, event ->
                row.style(style -> style.background(new ColorRectTexture(0xFF493533)))
            );
            row.addEventListener(UIEvents.MOUSE_LEAVE, event ->
                row.style(style -> style.background(new ColorRectTexture(0x00000000)))
            );
            row.addEventListener(UIEvents.CLICK, event -> {
                entry.action().run();
                hideMenu();
            });

            addChild(row);
        }
    }

    public void setOnHidden(Runnable onHidden) {
        this.onHidden = onHidden;
    }

    public void hideMenu() {
        clearAllChildren();
        setDisplay(false);

        if (onHidden != null)
            onHidden.run();
    }

    public record Entry(String label, Runnable action) {}
}
