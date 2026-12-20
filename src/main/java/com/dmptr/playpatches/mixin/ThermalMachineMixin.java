package com.dmptr.playpatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cofh.thermal.lib.common.block.entity.MachineBlockEntity", remap = false)
abstract class ThermalMachineMixin {
    @Shadow protected int processTick;
    @Shadow protected abstract void chargeEnergy();

    // Retain the active recipe so Thermal still invalidates it on input or catalyst changes.
    @Inject(method = "tickServer", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcofh/thermal/lib/common/block/entity/MachineBlockEntity;processTick()I"), cancellable = true)
    private void playpatches$waitForPower(CallbackInfo ci) {
        if (((ThermalEnergyAccessor) this).playpatches$energy().getEnergyStored() < processTick) {
            chargeEnergy();
            ci.cancel();
        }
    }

    @Redirect(method = "tickServer", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lcofh/thermal/lib/common/block/entity/MachineBlockEntity;processOff()V"))
    private void playpatches$keepProgress(@Coerce Object machine) {
        // A low buffer after a paid tick only pauses the next tick.
    }
}
