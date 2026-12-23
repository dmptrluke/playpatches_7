package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.ClientMemory;
import ol1v3.sodiumconfigpresets.Startup;
import ol1v3.sodiumconfigpresets.preset.GpuTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(value = Startup.class, remap = false)
abstract class PresetStartupMixin {
    // Limit automatic shader activation without restricting manual selection or changing the detected GPU.
    @ModifyArg(method = "applyDefault", at = @At(value = "INVOKE",
            target = "Lol1v3/sodiumconfigpresets/preset/PresetStore;defaultFor(Lol1v3/sodiumconfigpresets/preset/GpuTier;)Lol1v3/sodiumconfigpresets/preset/Preset;"))
    private static GpuTier playpatches$limitStartupTier(GpuTier tier) {
        return tier == GpuTier.HIGH && ClientMemory.belowRecommendation() ? GpuTier.MID : tier;
    }
}
