package com.mantodea.minecrpg.client.ui.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.mantodea.minecrpg.inventory.ManagedInventory;
import com.mantodea.minecrpg.inventory.ManagedInventoryHandler;
import com.mantodea.minecrpg.client.inventory.ManagedInventoryStore;

import dev.vfyjxf.taffy.style.FlexDirection;
import net.minecraft.client.Minecraft;

public final class ManagedInventoryElement extends UIElement {
    private static final UUID EMPTY_OWNER = new UUID(0L, 0L);

    private int columns = 8;

    private ManagedInventory inventory;

    private final List<ItemSlot> itemSlots = new ArrayList<>();

    private java.util.function.IntConsumer slotRightClickHandler;

    public ManagedInventoryElement() {
        layout(layout -> layout
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(dev.vfyjxf.taffy.style.AlignItems.FLEX_START)
        );
    }

    public ManagedInventoryElement setSlotRightClickHandler(java.util.function.IntConsumer handler) {
        this.slotRightClickHandler = handler;
        return this;
    }

    public ManagedInventoryElement setColumns(int columns) {
        if (columns > 0)
            this.columns = columns;

        return this;
    }

    public ManagedInventoryElement initialize() {
        bindDefaultInventory();
        rebuild();
        return this;
    }

    private void bindDefaultInventory() {
        if (inventory != null)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            inventory = ManagedInventoryStore.getOrCreate(EMPTY_OWNER);
            return;
        }

        var ownerId = minecraft.player.getUUID();
        inventory = ManagedInventoryStore.getOrCreate(ownerId);
    }

    private void rebuild() {
        clearAllChildren();
        itemSlots.clear();

        if (inventory == null)
            return;

        ManagedInventoryHandler handler = inventory.getHandler();

        for (var start = 0; start < inventory.size(); start += columns) {
            var row = new UIElement();

            row.layout(layout -> layout
                .width(columns * CharacterItemSlot.SIZE)
                .height(CharacterItemSlot.SIZE)
                .flexDirection(FlexDirection.ROW)
                .alignItems(dev.vfyjxf.taffy.style.AlignItems.CENTER)
            );

            var end = Math.min(start + columns, inventory.size());

            for (var index = start; index < end; index++) {
                var slot = new CharacterItemSlot();
                var slotIndex = index;

                slot.bind(handler, slotIndex);
                slot.setRightClickHandler(() -> {
                    if (!slot.getValue().isEmpty() && slotRightClickHandler != null)
                        slotRightClickHandler.accept(slotIndex);
                });

                itemSlots.add(slot);
                row.addChild(slot);
            }

            addChild(row);
        }
    }

}
