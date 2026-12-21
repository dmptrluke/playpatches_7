package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.OculusCompat;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "toni.sodiumdynamiclights.DynamicLightsConfig", remap = false)
abstract class DynamicLightsConfigMixin {
    // Let shaders handle held lights without overwriting the player's lighting mode.
    @ModifyExpressionValue(method = "getDynamicLightsMode", at = @At(
        value = "FIELD",
        target = "Ltoni/sodiumdynamiclights/SodiumDynamicLights;steppedAside:Z"
    ))
    private boolean playpatches$deferToShaders(boolean steppedAside) {
        return steppedAside || OculusCompat.isShaderPackActive();
    }
}
