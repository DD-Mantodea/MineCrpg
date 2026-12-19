package com.mantodea.minecrpg.client.ui.inventory;

import com.mantodea.minecrpg.MineCrpg;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.gui.util.DrawerHelper;

import dev.vfyjxf.taffy.style.AlignItems;
import net.minecraft.world.item.ItemStack;

public final class CharacterItemSlot extends ItemSlot {
    public static final int SIZE = 24;

    private static final float ITEM_INSET = 2.0F;

    private static final float ITEM_SIZE = SIZE - ITEM_INSET * 2.0F;

    private Runnable rightClickHandler;

    private static long lastDebugAt;

    public CharacterItemSlot() {
        super();

        layout(layout -> layout
            .width(SIZE)
            .height(SIZE)
            .paddingAll(0)
            .alignItems(AlignItems.CENTER)
        );

        style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/slot_frame.png")
        ));
    }

    @Override
    public void drawBackgroundAdditional(GUIContext guiContext) {
        var value = getValue();
        var hovered = isHover() || isSelfOrChildHover();
        var drawSlotOverlay = value.isEmpty() || !getSlotStyle().showSlotOverlayOnlyEmpty();

        if (!value.isEmpty() && System.currentTimeMillis() - lastDebugAt >= 500) {
            lastDebugAt = System.currentTimeMillis();
            MineCrpg.LOGGER.info(
                "[MineCrpg-CharUIDebug] slot item={} isHover={} selfOrChildHover={} hovered={} pos=({},{})",
                value.getItem(),
                isHover(),
                isSelfOrChildHover(),
                isHover() || isSelfOrChildHover(),
                getPositionX(),
                getPositionY()
            );
        }

        if (value.isEmpty() && !hovered && !drawSlotOverlay)
            return;

        var contentX = getContentX();
        var contentY = getContentY();
        var contentWidth = getContentWidth();
        var contentHeight = getContentHeight();

        guiContext.pose.pushPose();
        guiContext.pose.translate(contentX, contentY, 0.0F);
        guiContext.pose.scale(contentWidth / SIZE, contentHeight / SIZE, 1.0F);

        if (drawSlotOverlay)
            guiContext.drawTexture(getSlotStyle().slotOverlay(), 0.0F, 0.0F, SIZE, SIZE);

        if (!value.isEmpty())
            drawCharacterItemStack(guiContext, value);

        if (hovered)
            guiContext.drawTexture(getSlotStyle().hoverOverlay(), 0.0F, 0.0F, SIZE, SIZE);

        guiContext.pose.popPose();
    }

    private static void drawCharacterItemStack(GUIContext guiContext, ItemStack value) {
        guiContext.pose.pushPose();
        guiContext.pose.translate(ITEM_INSET, ITEM_INSET, 0.0F);
        guiContext.pose.scale(ITEM_SIZE / 16.0F, ITEM_SIZE / 16.0F, 1.0F);

        DrawerHelper.drawItemStack(
            guiContext.graphics,
            value,
            0,
            0,
            guiContext.elementColor,
            compactCount(value)
        );

        guiContext.pose.popPose();
    }

    public CharacterItemSlot setRightClickHandler(Runnable rightClickHandler) {
        this.rightClickHandler = rightClickHandler;
        return this;
    }

    @Override
    protected void onMouseDown(UIEvent event) {
        if (event.button == 1 && rightClickHandler != null) {
            rightClickHandler.run();
            event.stopPropagation();
            return;
        }

        super.onMouseDown(event);
    }

}
