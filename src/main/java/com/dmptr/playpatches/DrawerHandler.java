package com.dmptr.playpatches;

import net.minecraftforge.items.IItemHandler;

// Keep Storage Drawers classes out of Forge's shared inventory helpers.
public interface DrawerHandler {
    boolean playpatches$isController();

    static boolean isController(IItemHandler handler) {
        return handler instanceof DrawerHandler drawers && drawers.playpatches$isController();
    }
}
