package com.dmptr.playpatches.mixin;

import mekanism.api.math.FloatingLong;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "mekanism.generators.common.content.turbine.TurbineMultiblockData", remap = false)
abstract class TurbineMultiblockDataMixin {
    // Scale electricity per mB after counting blades. Changing steam enthalpy would also change reactor cooling.
    @Redirect(method = {"tick", "getProductionRate", "getMaxProduction"}, require = 3, at = @At(
        value = "INVOKE",
        target = "Lmekanism/api/math/FloatingLong;multiply(J)Lmekanism/api/math/FloatingLong;",
        ordinal = 0
    ))
    private FloatingLong playpatches$turbineEnergyPerSteam(FloatingLong energyPerBlade, long blades) {
        return energyPerBlade.multiply(blades).divideEquals(20);
    }
}
