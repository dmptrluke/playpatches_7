package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.teamabnormals.savage_and_ravage.common.block.RunedGloomyTilesBlock", remap = false)
abstract class RunedGloomyTilesMixin {
    @ModifyVariable(method = "shouldTrigger", at = @At("HEAD"), argsOnly = true)
    private static boolean playpatches$playerMask(boolean checkMask, Entity entity, boolean original) {
        return checkMask && entity instanceof Player;
    }
}
