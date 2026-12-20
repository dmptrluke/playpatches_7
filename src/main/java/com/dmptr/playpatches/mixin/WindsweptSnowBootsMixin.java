package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.rosemods.windswept.common.item.SnowBootsItem", remap = false)
abstract class WindsweptSnowBootsMixin {
    // Level.addParticle only renders these snowflakes on the client.
    @Inject(method = "canSpawnSnowParticle", at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipServerParticles(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!entity.level().isClientSide) cir.setReturnValue(false);
    }
}
