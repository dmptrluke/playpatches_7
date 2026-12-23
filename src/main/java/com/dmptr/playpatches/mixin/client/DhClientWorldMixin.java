package com.dmptr.playpatches.mixin.client;

import com.seibel.distanthorizons.core.multiplayer.client.ClientNetworkState;
import com.seibel.distanthorizons.core.world.DhClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(value = DhClientWorld.class, remap = false)
abstract class DhClientWorldMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
        target = "Lcom/seibel/distanthorizons/core/multiplayer/client/ClientNetworkState;sendConfigMessage()V"))
    private void playpatches$deferHandshake(ClientNetworkState network) {
        // DhSharedApiMixin sends this once the client can receive the reply.
    }
}
