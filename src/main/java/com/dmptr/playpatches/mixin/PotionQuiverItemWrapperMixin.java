package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "cofh.thermal.innovation.common.item.PotionQuiverItem$PotionQuiverItemWrapper", remap = false)
abstract class PotionQuiverItemWrapperMixin implements IFluidHandlerItem {
    @Inject(method = "isInfinite", at = @At("RETURN"), cancellable = true)
    private void playpatches$consumeInfusedArrows(ItemStack bow, Player shooter, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || (shooter != null && shooter.getAbilities().instabuild)) return;

        // Match Thermal's tipped arrow selection. CoFH skips both costs for infinite ammunition.
        ItemStack stack = getContainer();
        PotionQuiverAccessor quiver = (PotionQuiverAccessor) stack.getItem();
        if (stack.getOrCreateTag().getInt("Mode") == 1
                && getFluidInTank(0).getAmount() >= quiver.playpatches$fluidPerUse()) {
            cir.setReturnValue(false);
        }
    }

    @ModifyArg(method = "onArrowLoosed", index = 0, at = @At(value = "INVOKE",
        target = "Lcofh/thermal/innovation/common/item/PotionQuiverItem$PotionQuiverItemWrapper;drain(ILnet/minecraftforge/fluids/capability/IFluidHandler$FluidAction;)Lnet/minecraftforge/fluids/FluidStack;"))
    private int playpatches$requireFullDose(int amount) {
        return getFluidInTank(0).getAmount() >= amount ? amount : 0;
    }
}
