package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.FluidCapacity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "cofh.core.common.item.FluidContainerItem", remap = false)
abstract class FluidCapacityMixin implements FluidCapacity {}
