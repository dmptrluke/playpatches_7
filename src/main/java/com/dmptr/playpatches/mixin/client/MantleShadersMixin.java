package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.OculusCompat;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.mantle.config.Config;

@Pseudo
@Mixin(targets = "slimeknights.mantle.client.render.MantleShaders", remap = false)
abstract class MantleShadersMixin {
    // Oculus suppresses Mantle's custom fluid shader. Let Mantle choose its own fallback.
    @Redirect(method = "getConfiguredFluidShader", at = @At(
        value = "INVOKE",
        target = "Lnet/minecraftforge/common/ForgeConfigSpec$BooleanValue;get()Ljava/lang/Object;"
    ))
    private static Object playpatches$fluidShaderSetting(ForgeConfigSpec.BooleanValue setting) {
        if (setting == Config.ENABLE_FLUID_FOG_FIX && OculusCompat.isShaderPackActive()) {
            return false;
        }
        return setting.get();
    }
}
