package com.dmptr.playpatches;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Plan an entire result against the player's slots, merging before filling empty slots. */
public final class ResultTransfer {
    private ResultTransfer() {}

    public static boolean fits(AbstractContainerMenu menu, int first, ItemStack result) {
        int remaining = result.getCount();
        for (int i = first + 35; i >= first && remaining > 0; --i) {
            remaining -= space(menu.getSlot(i), result);
        }
        return remaining <= 0;
    }

    private static int space(Slot slot, ItemStack result) {
        ItemStack current = slot.getItem();
        if (!slot.mayPlace(result) || (!current.isEmpty() && !ItemStack.isSameItemSameTags(current, result))) {
            return 0;
        }
        int limit = Math.min(result.getMaxStackSize(), slot.getMaxStackSize(result));
        return Math.max(0, limit - current.getCount());
    }

    // Vanilla fills just one empty slot per move, even for a batch of unstackable results.
    public static boolean move(AbstractContainerMenu menu, int first, ItemStack result) {
        if (!fits(menu, first, result)) return false;

        for (int pass = 0; pass < 2; ++pass) {
            for (int i = first + 35; i >= first && !result.isEmpty(); --i) {
                Slot slot = menu.getSlot(i);
                ItemStack current = slot.getItem();
                if (current.isEmpty() != (pass == 1)) continue;
                int count = Math.min(space(slot, result), result.getCount());
                if (count == 0) continue;
                if (current.isEmpty()) {
                    slot.setByPlayer(result.split(count));
                } else {
                    current.grow(count);
                    result.shrink(count);
                    slot.setChanged();
                }
            }
        }
        return true;
    }
}
