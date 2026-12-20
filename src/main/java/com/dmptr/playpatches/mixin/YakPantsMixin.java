package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.teamabnormals.environmental.common.item.YakPantsItem", remap = false)
abstract class YakPantsMixin {
    @Inject(method = "onLivingUpdate", at = @At("HEAD"), cancellable = true)
    private static void playpatches$checkMount(LivingTickEvent event, CallbackInfo ci) {
        if (!(event.getEntity().getVehicle() instanceof LivingEntity)) ci.cancel();
    }
}
