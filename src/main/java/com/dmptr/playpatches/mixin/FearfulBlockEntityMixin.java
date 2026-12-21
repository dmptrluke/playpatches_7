package com.dmptr.playpatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.rosemods.windswept.common.block_entity.FearfulBlockEntity", remap = false)
abstract class FearfulBlockEntityMixin {
    // The wisp calls this shared scare search before its own turning logic.
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipScareSearch(CallbackInfo ci) {
        ci.cancel();
    }
}
