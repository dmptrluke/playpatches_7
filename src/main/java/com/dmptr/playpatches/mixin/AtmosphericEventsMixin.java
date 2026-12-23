package com.dmptr.playpatches.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.teamabnormals.atmospheric.core.other.AtmosphericEvents", remap = false)
abstract class AtmosphericEventsMixin {
    @Inject(method = "livingTick", at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipIdleHealing(LivingTickEvent event, CallbackInfo ci) {
        // Server players also check the Persistence advancement, even without a pending heal.
        var entity = event.getEntity();
        if (!(entity instanceof ServerPlayer) && !entity.getPersistentData().getBoolean("Heal")) ci.cancel();
    }
}
