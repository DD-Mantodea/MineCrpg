package com.mantodea.minecrpg.client.ui.component;

import java.util.ArrayList;
import java.util.List;

import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Transform2D;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.style.PropertyRegistry;
import com.lowdragmc.lowdraglib2.math.interpolate.Eases;
import com.mantodea.minecrpg.client.ui.hud.HoverHint;

import it.unimi.dsi.fastutil.floats.FloatObjectPair;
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

    private static final float ROW_SLIDE_DISTANCE = 12.0F;

    private static final float ROW_ANIMATION_SECONDS = 0.16F;

    private static final float ROW_ANIMATION_DELAY_SECONDS = 0.025F;

    private final ArrayList<Entry> currentEntries = new ArrayList<>();

    private final ArrayList<UIElement> currentRows = new ArrayList<>();

    private final ArrayList<Label> currentLabels = new ArrayList<>();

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
        currentEntries.clear();
        currentRows.clear();
        currentLabels.clear();
        currentEntries.addAll(entries);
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
            row.setOverflowVisible(false);

            var label = new Label();
            label.setText(entry.label(), false);
            label.setAllowHitTest(false);
            label.layout(layout -> layout
                .left(4)
                .width(menuWidth - BORDER * 2 - 8)
                .height(ROW_HEIGHT)
            );
            label.textStyle(style -> style
                .textAlignHorizontal(Horizontal.LEFT)
                .textAlignVertical(Vertical.CENTER)
                .textColor(0xFFE6D8B8)
            );
            label.style(style -> style.opacity(0.0F));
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
            currentRows.add(row);
            currentLabels.add(label);
        }
    }

    public void startAnimation() {
        for (var index = 0; index < currentLabels.size(); index++) {
            var label = currentLabels.get(index);
            var rowIndex = index;

            label.animation(animation -> animation
                .duration(ROW_ANIMATION_SECONDS)
                .delay(rowIndex * ROW_ANIMATION_DELAY_SECONDS)
                .ease(Eases.CUBIC_OUT)
                .style(
                    PropertyRegistry.TRANSFORM_2D,
                    FloatObjectPair.of(0.0F, new Transform2D().translate(-ROW_SLIDE_DISTANCE, 0.0F)),
                    FloatObjectPair.of(1.0F, new Transform2D().translate(0.0F, 0.0F))
                )
                .style(
                    PropertyRegistry.OPACITY,
                    FloatObjectPair.of(0.0F, 0.0F),
                    FloatObjectPair.of(1.0F, 1.0F)
                )
                .start()
            );
        }
    }

    public HoverHint hoverHintAt(float guiX, float guiY) {
        if (!isDisplayed() || currentRows.isEmpty())
            return null;

        for (var index = 0; index < currentRows.size(); index++) {
            var row = currentRows.get(index);
            var left = getPositionX() + row.getPositionX();
            var top = getPositionY() + row.getPositionY();

            if (guiX < left || guiX >= left + row.getSizeWidth()
                || guiY < top || guiY >= top + ROW_HEIGHT)
                continue;

            var entry = currentEntries.get(index);
            var text = entry.hint() == null || entry.hint().isBlank()
                ? entry.label()
                : entry.hint();

            return new HoverHint(
                text,
                Math.round(left),
                Math.round(top),
                Math.round(row.getSizeWidth()),
                ROW_HEIGHT,
                HoverHint.Placement.RIGHT
            );
        }

        return null;
    }

    public void setOnHidden(Runnable onHidden) {
        this.onHidden = onHidden;
    }

    public void hideMenu() {
        clearAllChildren();
        currentEntries.clear();
        currentRows.clear();
        currentLabels.clear();
        setDisplay(false);

        if (onHidden != null)
            onHidden.run();
    }

    public record Entry(String label, String hint, Runnable action) {
        public Entry(String label, Runnable action) {
            this(label, null, action);
        }
    }
}
