package com.dmptr.playpatches.mixin.client;

import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.world.AbstractDhWorld;
import com.seibel.distanthorizons.core.world.DhClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = SharedApi.class, remap = false)
abstract class DhSharedApiMixin {
    // DH drops the server's config reply if it arrives before the network executor exists.
    @Inject(method = "setDhWorld", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lcom/seibel/distanthorizons/core/util/threading/ThreadPoolUtil;setupThreadPools()V"))
    private static void playpatches$startHandshake(AbstractDhWorld world, CallbackInfo ci) {
        if (world instanceof DhClientWorld client) {
            client.networkState.sendConfigMessage();
        }
    }
}
