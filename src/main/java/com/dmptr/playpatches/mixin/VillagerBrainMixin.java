package com.dmptr.playpatches.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Villager.class, priority = 1500, remap = false)
abstract class VillagerBrainMixin {
    // Panic checks world time every 100 ticks, but the golem cooldown counts brain ticks.
    @TargetHandler(mixin = "me.wesley1808.servercore.mixin.features.ticking.VillagerMixin",
        name = "servercore$shouldTickBrain")
    @ModifyReturnValue(method = "@MixinSquared:Handler", at = @At("RETURN"), require = 0)
    private boolean playpatches$keepGolemTiming(boolean shouldTick, Brain<Villager> brain) {
        return shouldTick
            || brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)
            || brain.isActive(Activity.PANIC)
            || brain.hasMemoryValue(MemoryModuleType.GOLEM_DETECTED_RECENTLY);
    }
}
