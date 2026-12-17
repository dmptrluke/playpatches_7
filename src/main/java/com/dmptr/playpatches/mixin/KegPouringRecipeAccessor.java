package com.dmptr.playpatches.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "umpaz.brewinandchewin.common.crafting.KegPouringRecipe", remap = false)
public interface KegPouringRecipeAccessor {
    @Accessor("amount")
    int playpatches$servingSize();

    @Invoker("getContainer")
    ItemStack playpatches$getContainer(ItemStack filled);

    @Invoker("getFluid")
    FluidStack playpatches$getFluid(ItemStack filled);
}
