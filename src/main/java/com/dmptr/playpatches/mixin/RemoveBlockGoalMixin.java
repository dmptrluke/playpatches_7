package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RemoveBlockGoal.class, remap = false)
abstract class RemoveBlockGoalMixin extends MoveToBlockGoal {
    private RemoveBlockGoalMixin(PathfinderMob mob, double speed, int range) {
        super(mob, speed, range);
    }

    // Let Forge and claim protection decide every actual search, including the first after cooldown.
    @Inject(method = {"canUse", "m_8036_"}, at = @At("HEAD"), cancellable = true)
    private void playpatches$waitForSearch(CallbackInfoReturnable<Boolean> cir) {
        if (nextStartTick > 0) {
            nextStartTick--;
            cir.setReturnValue(false);
        }
    }
}
