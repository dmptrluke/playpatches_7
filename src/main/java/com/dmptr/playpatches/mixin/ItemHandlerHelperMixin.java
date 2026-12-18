package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.DrawerHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemHandlerHelper.class, remap = false)
abstract class ItemHandlerHelperMixin {
    @Inject(method = "insertItem", at = @At("HEAD"), cancellable = true)
    private static void playpatches$insertIntoController(IItemHandler handler, ItemStack stack, boolean simulate,
                                                        CallbackInfoReturnable<ItemStack> cir) {
        if (!DrawerHandler.isController(handler) || stack.isEmpty() || handler.getSlots() == 0) return;

        // Slot zero searches the whole network. Only partial transfers need Forge's remaining slot loop.
        int offered = stack.getCount();
        ItemStack remainder = handler.insertItem(0, stack, simulate);
        if (!remainder.isEmpty() && remainder.getCount() < offered) {
            for (int slot = 1; slot < handler.getSlots() && !remainder.isEmpty(); slot++) {
                remainder = handler.insertItem(slot, remainder, simulate);
            }
        }
        cir.setReturnValue(remainder);
    }
}
