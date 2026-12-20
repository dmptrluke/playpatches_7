package com.dmptr.playpatches.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NearestAttackableTargetGoal.class, priority = 1500, remap = false)
abstract class PearlNecklaceTargetMixin {
    // Critters and Companions returns zero range reduction for every other mob type.
    @TargetHandler(mixin = "io.github.bonsaistudi0s.crittersandcompanions.common.mixin.NearestAttackableTargetGoalMixin",
        name = "onInit")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0)
    private void playpatches$limitNecklaceChecks(Mob mob, Class<?> target, int interval, boolean mustSee,
            boolean mustReach, Predicate<LivingEntity> selector, CallbackInfo original, CallbackInfo ci) {
        if (mob.getType() != EntityType.GUARDIAN && mob.getType() != EntityType.DROWNED) ci.cancel();
    }
}
