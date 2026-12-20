package com.dmptr.playpatches.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, priority = 1500, remap = false)
abstract class RelicsEntityMixin {
    // Only Aqua Walker and Magma Walker handle fluid collisions, both for players.
    @TargetHandler(mixin = "it.hurts.sskirillss.relics.mixin.EntityMixin", name = "fluidCollision")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0)
    private void playpatches$skipFluidCollision(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof Player)) cir.setReturnValue(movement);
    }

    @TargetHandler(mixin = "it.hurts.sskirillss.relics.mixin.EntityMixin", name = "getBlockSpeedFactor")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0)
    private void playpatches$skipSkateSpeed(CallbackInfoReturnable<Float> original, CallbackInfo ci) {
        if (!((Object) this instanceof Player)) ci.cancel();
    }
}
