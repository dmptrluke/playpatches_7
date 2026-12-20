package com.dmptr.playpatches;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

// Keep Storage Drawers classes out of Forge's shared inventory helpers.
public interface DrawerHandler {
    boolean playpatches$isController();
    boolean playpatches$unpack(List<ItemStack> items, boolean simulate);

    static boolean isController(IItemHandler handler) {
        return handler instanceof DrawerHandler drawers && drawers.playpatches$isController();
    }
}
