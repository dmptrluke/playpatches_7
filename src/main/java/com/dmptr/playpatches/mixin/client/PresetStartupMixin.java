package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.ClientMemory;
import com.dmptr.playpatches.client.GraphicsStartup;
import com.dmptr.playpatches.client.HorizonOptions;
import com.dmptr.playpatches.client.MemoryWarningScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModList;
import ol1v3.sodiumconfigpresets.Gpu;
import ol1v3.sodiumconfigpresets.Presets;
import ol1v3.sodiumconfigpresets.Startup;
import ol1v3.sodiumconfigpresets.preset.GpuTier;
import ol1v3.sodiumconfigpresets.preset.Preset;
import ol1v3.sodiumconfigpresets.preset.PresetStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = Startup.class, remap = false)
abstract class PresetStartupMixin {
    // Keep first-run selection pending if the player quits to change the heap size.
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private static void playpatches$waitForMemoryWarning(Minecraft client, CallbackInfo ci) {
        if (client.screen instanceof MemoryWarningScreen) ci.cancel();
    }

    // Only a fresh instance should get automatic settings, even if the GPU name changes.
    @Inject(method = "applyDefault", at = @At("HEAD"), cancellable = true)
    private static void playpatches$preserveSettings(CallbackInfo ci) {
        var store = Presets.store();
        if (store.startupDefaultAppliedFor() != null) {
            ci.cancel();
        } else if (!GraphicsStartup.takeFirstRun()) {
            // Upgrades from before presets had no DH. Its stock settings would enable generation.
            if (ModList.get().isLoaded("distanthorizons")) HorizonOptions.disableDistantTerrain();
            store.startupDefaultApplied(Gpu.current().renderer(), null);
            ci.cancel();
        }
    }

    @Redirect(method = "applyDefault", at = @At(value = "INVOKE",
            target = "Lol1v3/sodiumconfigpresets/preset/PresetStore;defaultFor(Lol1v3/sodiumconfigpresets/preset/GpuTier;)Lol1v3/sodiumconfigpresets/preset/Preset;"))
    private static Preset playpatches$startupPreset(PresetStore store, GpuTier tier) {
        if (Runtime.getRuntime().maxMemory() < (5L << 30)) return store.defaultFor(GpuTier.LOW);
        if (tier != GpuTier.HIGH || !ClientMemory.belowRecommendation()) return store.defaultFor(tier);

        // Quality is the non-shader option for high-end GPUs with 6–8 GiB available.
        if (!ClientMemory.belowWarningThreshold()) {
            Preset quality = store.byName("Quality");
            if (quality != null) return quality;
        }
        return store.defaultFor(GpuTier.MID);
    }
}
