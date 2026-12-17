package com.mantodea.minecrpg.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

public final class ManagedInventory {
    private final UUID ownerId;

    private final List<ManagedSlot> slots = new ArrayList<>();

    private final ManagedInventoryHandler handler = new ManagedInventoryHandler(this);

    public ManagedInventory(UUID ownerId, int capacity) {
        this.ownerId = ownerId;

        for (var index = 0; index < capacity; index++)
            slots.add(new ManagedSlot());
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public int size() {
        return slots.size();
    }

    public ManagedSlot slot(int index) {
        return slots.get(index);
    }

    public ItemStack getStack(int index) {
        return slots.get(index).getStack();
    }

    public void setStack(int index, ItemStack stack) {
        slots.get(index).setStack(stack);
    }

    public ManagedInventoryHandler getHandler() {
        return handler;
    }

    public List<ManagedSlot> slots() {
        return List.copyOf(slots);
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        var items = new ListTag();

        for (var index = 0; index < slots.size(); index++) {
            var stack = slots.get(index).getStack();

            if (stack.isEmpty())
                continue;

            var entry = new CompoundTag();
            entry.putInt("Slot", index);
            entry.put("Stack", stack.save(registries));
            items.add(entry);
        }

        tag.put("Items", items);
        return tag;
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        for (var slot : slots)
            slot.setStack(ItemStack.EMPTY);

        if (tag == null || !tag.contains("Items"))
            return;

        var items = tag.getList("Items", 10);

        for (var index = 0; index < items.size(); index++) {
            var entry = items.getCompound(index);
            var slotIndex = entry.getInt("Slot");

            if (slotIndex < 0 || slotIndex >= slots.size())
                continue;

            if (!entry.contains("Stack"))
                continue;

            var stack = ItemStack.parseOptional(registries, entry.getCompound("Stack"));
            slots.get(slotIndex).setStack(stack);
        }
    }
}
