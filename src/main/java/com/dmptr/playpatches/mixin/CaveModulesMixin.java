package com.dmptr.playpatches.mixin;

import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.yungnickyoung.minecraft.yungscavebiomes.services.ForgeModulesLoader", remap = false)
abstract class CaveModulesMixin {
    // The region hook is the final call in 2.0.5. Keep configuration and networking intact.
    @Inject(method = "loadModules", at = @At(
        value = "INVOKE",
        target = "Lcom/yungnickyoung/minecraft/yungscavebiomes/module/TerraBlenderModuleForge;init()V"
    ), cancellable = true, allow = 1)
    private void playpatches$skipRegionRegistration(CallbackInfo ci) {
        if (!ModList.get().isLoaded("terrablender")) {
            ci.cancel();
        }
    }
}
