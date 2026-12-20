package com.dmptr.playpatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.mehvahdjukaar.sleep_tight.core.ModEvents", remap = false)
abstract class SleepTightKillMixin {
    // Invigorated's death hook invokes killedEntity a second time, even without the effect.
    @Inject(method = "onEntityKilled", at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipInvigoratedKill(CallbackInfo ci) {
        ci.cancel();
    }
}
