package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.ShaderProfiles;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Pseudo
@Mixin(targets = "ol1v3.sodiumconfigpresets.preset.Preset", remap = false)
abstract class PresetMixin {
    // Cosmetic changes shouldn't deselect the active performance profile.
    @WrapOperation(method = "shadersMatch", at = @At(value = "INVOKE", target = "Ljava/util/Map;equals(Ljava/lang/Object;)Z"))
    private boolean playpatches$matchProfile(Map<?, ?> options, Object saved, Operation<Boolean> original) {
        if (saved instanceof Map<?, ?> current && ShaderProfiles.isProfile(options)) {
            return ShaderProfiles.matches(options, current);
        }
        return original.call(options, saved);
    }
}
