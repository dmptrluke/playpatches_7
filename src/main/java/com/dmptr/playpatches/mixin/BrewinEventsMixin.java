package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "umpaz.brewinandchewin.common.event.BnCCommonEvents", remap = false)
abstract class BrewinEventsMixin {
    // Both damage handlers require these capabilities. Never defer damage on a mob that won't tick it.
    @Inject(method = "attachEntityCapabilities", at = @At("HEAD"), cancellable = true)
    private static void playpatches$attachPlayerEffects(AttachCapabilitiesEvent<Entity> event, CallbackInfo ci) {
        if (!(event.getObject() instanceof Player)) ci.cancel();
    }

    @Inject(method = "onLivingTick", at = @At("HEAD"), cancellable = true)
    private static void playpatches$tickPlayerEffects(LivingTickEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof Player)) ci.cancel();
    }
}
