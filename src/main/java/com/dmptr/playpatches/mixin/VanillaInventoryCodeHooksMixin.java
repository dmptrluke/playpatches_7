package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.DrawerHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.VanillaInventoryCodeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = VanillaInventoryCodeHooks.class, remap = false)
abstract class VanillaInventoryCodeHooksMixin {
    @Shadow
    private static ItemStack insertStack(BlockEntity source, Object destination, IItemHandler handler,
                                         ItemStack stack, int slot) {
        throw new AssertionError();
    }

    // A hopper offers one item, so the controller's network-wide slot can never accept it partially.
    @Inject(method = "putStackInInventoryAllSlots", at = @At("HEAD"), cancellable = true)
    private static void playpatches$tryControllerOnce(BlockEntity source, Object destination, IItemHandler handler,
                                                     ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (source instanceof HopperBlockEntity && stack.getCount() == 1
                && DrawerHandler.isController(handler) && handler.getSlots() > 0) {
            cir.setReturnValue(insertStack(source, destination, handler, stack, 0));
        }
    }
}
