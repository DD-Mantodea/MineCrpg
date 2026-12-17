package com.mantodea.minecrpg.inventory;

import net.minecraft.world.item.ItemStack;

public final class ManagedSlot {
    private ItemStack stack = ItemStack.EMPTY;

    private boolean locked;

    public ItemStack getStack() {
        return stack;
    }

    public void setStack(ItemStack stack) {
        this.stack = stack == null ? ItemStack.EMPTY : stack;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
