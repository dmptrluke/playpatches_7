package com.dmptr.playpatches;

import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawer;
import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawerAttributesProvider;
import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawerGroup;
import com.jaquadro.minecraft.storagedrawers.api.storage.IFractionalDrawer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** Storage Drawers exposes both physical slots and a virtual slot covering the same inventory. */
public final class DrawerDelivery {
    private DrawerDelivery() {}

    private record Deposit(IDrawer drawer, ItemStack item, int count) {}

    public static boolean unpack(IDrawerGroup group, Direction side, List<ItemStack> items, boolean simulate) {
        if (side != null && group instanceof IDrawerAttributesProvider provider
                && !provider.getDrawerAttributes().getSidedConnectionModeAbs(side).canExtPush()) return false;

        // A compacting drawer shares one pool across all its forms. Reserve in smallest units.
        Map<Object, Long> reserved = new IdentityHashMap<>();
        Map<Object, Integer> assigned = new IdentityHashMap<>();
        List<Deposit> plan = new ArrayList<>();
        int[] slots = group.getAccessibleDrawerSlots();
        for (ItemStack stack : items) {
            int left = stack.getCount();
            for (int pass = 0; pass < 2 && left > 0; pass++) {
                for (int slot : slots) {
                    IDrawer drawer = group.getDrawer(slot);
                    if (!drawer.isEnabled() || drawer.isMissing() || drawer.isEmpty() != (pass == 1)) continue;
                    var attrs = drawer.getAttributes();
                    if (attrs.isSuspended() || (side != null && !attrs.getSidedConnectionModeAbs(side).canExtPush())
                            || !drawer.canItemBeStored(stack)) continue;

                    Object key = drawer instanceof IFractionalDrawer ? attrs : drawer;
                    int scale = drawer instanceof IFractionalDrawer form ? Math.max(1, form.getConversionRate()) : 1;
                    Integer index = assigned.get(key);
                    if (index != null && !ItemStack.isSameItemSameTags(plan.get(index).item(), stack)) continue;

                    long free = drawer.isEmpty() ? drawer.getMaxCapacity(stack) : drawer.getRemainingCapacity();
                    long used = reserved.getOrDefault(key, 0L);
                    int count = (int) Math.min(left, free - (used + scale - 1) / scale);
                    if (count <= 0) continue;
                    // Initialising a compacting drawer can change its first slot from ingots to blocks.
                    // Submit every stack assigned to the empty drawer as one deposit.
                    if (index == null) {
                        if (drawer.isEmpty()) assigned.put(key, plan.size());
                        plan.add(new Deposit(drawer, stack, count));
                    } else {
                        Deposit previous = plan.get(index);
                        plan.set(index, new Deposit(previous.drawer(), stack, previous.count() + count));
                    }
                    reserved.put(key, used + (long) count * scale);
                    left -= count;
                    if (left == 0) break;
                }
            }
            if (left != 0) return false;
        }
        return simulate || deliver(plan);
    }

    private static boolean deliver(List<Deposit> plan) {
        List<Deposit> applied = new ArrayList<>();
        for (var deposit : plan) {
            IDrawer drawer = deposit.drawer();
            if (drawer.isEmpty()) drawer = drawer.setStoredItem(deposit.item());
            int remainder = drawer.adjustStoredItemCount(deposit.count());
            applied.add(new Deposit(drawer, deposit.item(), deposit.count() - remainder));
            if (remainder == 0) continue;

            for (int i = applied.size() - 1; i >= 0; i--) {
                var undo = applied.get(i);
                undo.drawer().adjustStoredItemCount(-undo.count());
            }
            return false;
        }
        return true;
    }
}
