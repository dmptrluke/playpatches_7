package com.dmptr.playpatches.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SnowLayerBlock.class, priority = 1500, remap = false)
abstract class WindsweptSnowLayerMixin {
    // Exit only Windswept's handler, after rain washing and before its ice lantern search.
    @TargetHandler(mixin = "com.rosemods.windswept.core.mixin.SnowLayerBlockMixin", name = "randomTick")
    @Inject(method = "@MixinSquared:Handler", require = 0, cancellable = true,
        at = @At(value = "NEW", target = "net/minecraft/world/phys/AABB"))
    private void playpatches$checkMeltLight(BlockState state, ServerLevel level, BlockPos pos,
                                           RandomSource random, CallbackInfo original, CallbackInfo ci) {
        if (level.getBrightness(LightLayer.BLOCK, pos) <= 11) ci.cancel();
    }
}
