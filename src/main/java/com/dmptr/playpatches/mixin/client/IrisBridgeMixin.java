package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.ShaderProfiles;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.Properties;

@Pseudo
@Mixin(targets = "ol1v3.sodiumconfigpresets.iris.IrisBridge", remap = false)
abstract class IrisBridgeMixin {
    // Reuse the destination pack's settings even when switching from a different shader pack.
    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Ljava/util/Map;equals(Ljava/lang/Object;)Z"))
    private static boolean playpatches$compareProfile(Map<?, ?> options, Object saved, Operation<Boolean> original,
            @Share("settings") LocalRef<Map<?, ?>> settings) {
        if (saved instanceof Map<?, ?> current && ShaderProfiles.isProfile(options)) {
            settings.set(current);
            return ShaderProfiles.matches(options, current);
        }
        return original.call(options, saved);
    }

    // Sodium Config Presets replaces the entire file. Seed it before it writes the profile values.
    @ModifyExpressionValue(method = "apply", at = @At(value = "NEW", target = "java/util/Properties"))
    private static Properties playpatches$keepCustomSettings(Properties properties,
            @Share("settings") LocalRef<Map<?, ?>> settings) {
        if (settings.get() != null) properties.putAll(settings.get());
        return properties;
    }
}
