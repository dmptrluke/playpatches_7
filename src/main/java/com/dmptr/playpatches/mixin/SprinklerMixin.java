package com.dmptr.playpatches.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 1500, remap = false)
abstract class SprinklerMixin {
    // Negative timers are ignition immunity. Only positive timers need extinguishing.
    @TargetHandler(mixin = "com.possible_triangle.sliceanddice.mixins.EntityMixin", name = "baseTick")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0)
    private void playpatches$checkFireTimer(CallbackInfo original, CallbackInfo ci) {
        if (((Entity) (Object) this).getRemainingFireTicks() <= 0) ci.cancel();
    }
}
