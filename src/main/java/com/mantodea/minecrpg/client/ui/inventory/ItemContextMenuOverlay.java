package com.mantodea.minecrpg.client.ui.inventory;

import java.util.List;

import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;

import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;

public final class ItemContextMenuOverlay extends UIElement {
    public static final int WIDTH = 96;

    private int baseHeight = 14;

    public ItemContextMenuOverlay() {
        layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );
        style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/context_menu.png")
                .setBorder(8, 8, 8, 8)
        ));
        setDisplay(false);
    }

    public void showAt(float x, float y, List<Entry> entries) {
        clearAllChildren();
        setDisplay(true);
        baseHeight = 14 + entries.size() * 17;

        layout(layout -> layout
            .left(x)
            .top(y)
            .width(WIDTH)
            .height(baseHeight)
        );

        for (var entry : entries) {
            var button = new Button();
            button.setText(entry.label(), false);
            button.layout(layout -> layout.width(WIDTH - 12).height(15).marginTop(1));
            button.setOnClick(event -> {
                entry.action().run();
                hideMenu();
            });
            addChild(button);
        }
    }

    public void hideMenu() {
        clearAllChildren();
        setDisplay(false);
    }

    public record Entry(String label, Runnable action) {}
}
