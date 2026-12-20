package com.dmptr.playpatches.mixin;

import cofh.lib.common.energy.EnergyStorageCoFH;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "cofh.thermal.lib.common.block.entity.AugmentableBlockEntity", remap = false)
interface ThermalEnergyAccessor {
    @Accessor("energyStorage")
    EnergyStorageCoFH playpatches$energy();
}
