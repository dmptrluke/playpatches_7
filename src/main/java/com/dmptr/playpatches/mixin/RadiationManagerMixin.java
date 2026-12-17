package com.dmptr.playpatches.mixin;

import com.google.common.collect.Table;
import mekanism.common.lib.radiation.RadiationManager.LevelAndMaxMagnitude;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static mekanism.common.lib.radiation.RadiationManager.BASELINE;

@Pseudo
@Mixin(targets = "mekanism.common.lib.radiation.RadiationManager", remap = false)
abstract class RadiationManagerMixin {
    @Shadow @Final private Table<?, ?, ?> radiationTable;

    @Inject(method = "getRadiationLevelAndMaxMagnitude(Lmekanism/api/Coord4D;)"
        + "Lmekanism/common/lib/radiation/RadiationManager$LevelAndMaxMagnitude;",
        at = @At("HEAD"), cancellable = true)
    private void playpatches$checkSources(CallbackInfoReturnable<LevelAndMaxMagnitude> ci) {
        if (radiationTable.isEmpty()) {
            ci.setReturnValue(new LevelAndMaxMagnitude(BASELINE, BASELINE));
        }
    }
}
