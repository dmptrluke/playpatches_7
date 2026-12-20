package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.ResultTransfer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
    "net.minecraft.world.inventory.StonecutterMenu",
    "net.minecraft.world.inventory.MerchantMenu",
    "com.teamabnormals.woodworks.common.inventory.SawmillMenu"
}, remap = false)
abstract class CuttingResultMixin {
    @Inject(method = {"quickMoveStack", "m_7648_"}, at = @At("HEAD"), cancellable = true)
    private void playpatches$requireSpace(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        int result = menu instanceof MerchantMenu ? 2 : 1;
        if (index == result && !ResultTransfer.fits(menu, result + 1, menu.getSlot(index).getItem())) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
