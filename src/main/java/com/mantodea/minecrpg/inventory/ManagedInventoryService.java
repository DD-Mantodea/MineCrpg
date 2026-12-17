package com.mantodea.minecrpg.inventory;

import net.minecraft.world.item.ItemStack;

public final class ManagedInventoryService {
    private ManagedInventoryService() {}

    public static ItemStack addItem(ManagedInventory inventory, ItemStack stack) {
        if (inventory == null || stack == null || stack.isEmpty())
            return stack == null ? ItemStack.EMPTY : stack;

        var remainder = stack.copy();

        for (var index = 0; index < inventory.size() && !remainder.isEmpty(); index++) {
            var slot = inventory.slot(index);

            if (slot.isLocked())
                continue;

            var current = slot.getStack();

            if (!current.isEmpty() && ItemStack.isSameItemSameComponents(current, remainder)) {
                var limit = Math.min(64, remainder.getMaxStackSize());
                var space = limit - current.getCount();

                if (space <= 0)
                    continue;

                var moved = Math.min(space, remainder.getCount());
                var merged = current.copy();
                merged.setCount(current.getCount() + moved);
                slot.setStack(merged);
                remainder.shrink(moved);
            }
        }

        for (var index = 0; index < inventory.size() && !remainder.isEmpty(); index++) {
            var slot = inventory.slot(index);

            if (slot.isLocked() || !slot.getStack().isEmpty())
                continue;

            var moved = Math.min(remainder.getCount(), Math.min(64, remainder.getMaxStackSize()));
            var placed = remainder.copy();
            placed.setCount(moved);
            slot.setStack(placed);
            remainder.shrink(moved);
        }

        return remainder;
    }

    public static ItemStack removeStack(ManagedInventory inventory, int slotIndex) {
        if (inventory == null || slotIndex < 0 || slotIndex >= inventory.size())
            return ItemStack.EMPTY;

        var slot = inventory.slot(slotIndex);

        if (slot.isLocked())
            return ItemStack.EMPTY;

        var stack = slot.getStack();
        slot.setStack(ItemStack.EMPTY);
        return stack;
    }

    public static boolean moveStack(ManagedInventory inventory, int from, int to) {
        if (inventory == null || from < 0 || to < 0 || from >= inventory.size() || to >= inventory.size())
            return false;

        if (from == to)
            return false;

        var fromSlot = inventory.slot(from);
        var toSlot = inventory.slot(to);

        if (fromSlot.isLocked() || toSlot.isLocked())
            return false;

        var fromStack = fromSlot.getStack();
        var toStack = toSlot.getStack();

        if (fromStack.isEmpty())
            return false;

        if (toStack.isEmpty()) {
            toSlot.setStack(fromStack.copy());
            fromSlot.setStack(ItemStack.EMPTY);
            return true;
        }

        if (!ItemStack.isSameItemSameComponents(fromStack, toStack))
            return false;

        var limit = Math.min(64, fromStack.getMaxStackSize());
        var space = limit - toStack.getCount();

        if (space <= 0)
            return false;

        var moved = Math.min(space, fromStack.getCount());
        var merged = toStack.copy();
        merged.setCount(toStack.getCount() + moved);
        toSlot.setStack(merged);

        var remainder = fromStack.copy();
        remainder.shrink(moved);
        fromSlot.setStack(remainder.isEmpty() ? ItemStack.EMPTY : remainder);
        return true;
    }
}
