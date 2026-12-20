package com.dmptr.playpatches.mixin;

import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import umpaz.brewinandchewin.common.utility.KegRecipeWrapper;

@Mixin(targets = "umpaz.brewinandchewin.common.crafting.CreatePotionPouringRecipe", remap = false)
abstract class KegPotionMixin {
    @Inject(method = "getFluid", at = @At("HEAD"), cancellable = true)
    private void playpatches$pour(ItemStack bottle, CallbackInfoReturnable<FluidStack> cir) {
        cir.setReturnValue(PotionFluidHandler.getFluidFromPotionItem(bottle));
    }

    @Inject(method = "assemble", at = @At("HEAD"), cancellable = true)
    private void playpatches$bottle(KegRecipeWrapper keg, RegistryAccess access, CallbackInfoReturnable<ItemStack> cir) {
        // Brewin checks the recipe against an empty keg when inserting the first potion.
        if (keg.getFluid(0).isEmpty()) return;
        cir.setReturnValue(PotionFluidHandler.fillBottle(new ItemStack(Items.GLASS_BOTTLE), keg.getFluid(0).copy()));
    }
}
