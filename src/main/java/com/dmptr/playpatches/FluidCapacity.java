package com.dmptr.playpatches;

import cofh.lib.api.ContainerType;
import cofh.lib.api.item.IFluidContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public interface FluidCapacity extends IFluidContainerItem {
    @Override
    default int fill(ItemStack stack, FluidStack fluid, IFluidHandler.FluidAction action) {
        if (!isCreative(stack, ContainerType.FLUID) && getFluidAmount(stack) >= getCapacity(stack)) {
            return 0;
        }
        return IFluidContainerItem.super.fill(stack, fluid, action);
    }
}
