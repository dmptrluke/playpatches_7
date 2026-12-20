package com.dmptr.playpatches.mixin;

import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cofh.thermal.core.util.managers.dynamo.DisenchantmentFuelManager", remap = false)
abstract class DisenchantmentFuelMixin {
    @Shadow protected List<?> convertedFuels;

    @Inject(method = "clear", at = @At("HEAD"))
    private void playpatches$clearBooks(CallbackInfo ci) {
        convertedFuels.clear();
    }
}
