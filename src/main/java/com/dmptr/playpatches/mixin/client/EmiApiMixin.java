package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.EmiAdminControls;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.emi.emi.api.EmiApi", remap = false)
abstract class EmiApiMixin {
    @Inject(method = "isCheatMode", at = @At("HEAD"), cancellable = true)
    private static void playpatches$sessionCheats(CallbackInfoReturnable<Boolean> cir) {
        Boolean enabled = EmiAdminControls.cheatOverride();
        if (enabled != null) cir.setReturnValue(enabled);
    }
}
