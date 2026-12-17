package com.dmptr.playpatches.mixin;

import com.teamabnormals.allurement.core.AllurementConfig;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.teamabnormals.allurement.core.other.AllurementEvents", remap = false)
abstract class AllurementEventsMixin {
    @Inject(method = "onLivingUpdate", at = @At("HEAD"), cancellable = true)
    private static void playpatches$checkRepairTime(LivingTickEvent event, CallbackInfo ci) {
        long time = event.getEntity().level().getGameTime();
        if (time % AllurementConfig.COMMON.reformingTickRate.get() != 0) ci.cancel();
    }
}
