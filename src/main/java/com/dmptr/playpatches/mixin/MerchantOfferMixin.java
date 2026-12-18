package com.dmptr.playpatches.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MerchantOffer.class, remap = false)
abstract class MerchantOfferMixin {
    // Cap stacked discounts after demand and reputation so the displayed price matches the payment.
    @Inject(method = {"getCostA", "m_45358_"}, at = @At("RETURN"))
    private void playpatches$limitDiscount(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack price = cir.getReturnValue();
        if (price.isEmpty()) return;

        ItemStack base = ((MerchantOffer) (Object) this).getBaseCostA();
        // Some modded trades ask for more than a stack. Vanilla caps those prices at one stack.
        int minimum = (Math.min(base.getCount(), base.getMaxStackSize()) + 1) / 2;
        if (price.getCount() < minimum) {
            price.setCount(minimum);
        }
    }
}
