package com.dmptr.playpatches.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Minecraft.class, remap = false)
abstract class InventoryReturnMixin {
    // These viewers keep the server menu open. InventoryMenu.removed clears its client result unconditionally.
    @WrapOperation(method = {"setScreen", "m_91152_"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/Screen;m_7861_()V"))
    private void playpatches$retainResult(Screen current, Operation<Void> remove, @Local(argsOnly = true) Screen next) {
        if (current instanceof InventoryScreen inventory && next != null
                && (next.getClass().getName().startsWith("dev.emi.emi.screen.")
                || next.getClass().getName().startsWith("com.evandev.fieldguide.client.gui.screens."))) {
            var result = inventory.getMenu().getSlot(0);
            var before = result.getItem().copy();
            remove.call(current);
            // FastWorkbench ignores Slot.set on its result slot.
            if (!before.isEmpty() && !result.hasItem()) result.container.setItem(0, before);
        } else {
            remove.call(current);
        }
    }
}
