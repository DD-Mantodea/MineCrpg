package com.mantodea.minecrpg.inventory;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public final class ManagedInventoryHandler implements IItemHandlerModifiable {
    private final ManagedInventory inventory;

    ManagedInventoryHandler(ManagedInventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public int getSlots() {
        return inventory.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return inventory.getStack(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < 0 || slot >= inventory.size() || stack.isEmpty() || inventory.slot(slot).isLocked())
            return stack;

        var current = inventory.getStack(slot);

        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stack))
            return stack;

        var limit = Math.min(getSlotLimit(slot), stack.getMaxStackSize());
        var space = limit - current.getCount();

        if (space <= 0)
            return stack;

        var moved = Math.min(space, stack.getCount());

        if (!simulate) {
            var copy = stack.copy();
            copy.setCount(current.getCount() + moved);
            inventory.setStack(slot, copy);
        }

        if (moved >= stack.getCount())
            return ItemStack.EMPTY;

        var remainder = stack.copy();
        remainder.setCount(stack.getCount() - moved);

        return remainder;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < 0 || slot >= inventory.size() || amount <= 0 || inventory.slot(slot).isLocked())
            return ItemStack.EMPTY;

        var current = inventory.getStack(slot);

        if (current.isEmpty())
            return ItemStack.EMPTY;

        var removed = Math.min(amount, current.getCount());

        if (!simulate) {
            if (removed >= current.getCount()) {
                inventory.setStack(slot, ItemStack.EMPTY);
            } else {
                var remainder = current.copy();
                remainder.shrink(removed);
                inventory.setStack(slot, remainder);
            }
        }

        var result = current.copy();
        result.setCount(removed);
        return result;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < inventory.size() && !inventory.slot(slot).isLocked();
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot >= 0 && slot < inventory.size() && !inventory.slot(slot).isLocked())
            inventory.setStack(slot, stack);
    }
}
