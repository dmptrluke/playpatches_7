package com.dmptr.playpatches.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = 1500, remap = false)
abstract class RelicsLivingEntityMixin {
    @TargetHandler(mixin = "it.hurts.sskirillss.relics.mixin.LivingEntityMixin", name = "setBlockFriction")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0)
    private void playpatches$skipRelicFriction(float friction, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof Player)) cir.setReturnValue(friction);
    }
}
