package com.dmptr.playpatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "mekanism.generators.common.content.fusion.FusionReactorMultiblockData", remap = false)
abstract class FusionReactorMultiblockDataMixin {
    // Premixed D-T bypasses the injection setting. Cap the amount used for both fuel removal and plasma heating.
    @ModifyVariable(method = "burnFuel", at = @At("STORE"), ordinal = 0)
    private long playpatches$limitFusionBurn(long fuelBurned) {
        return Math.min(fuelBurned, 120L);
    }
}
