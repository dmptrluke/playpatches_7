package com.dmptr.playpatches.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "owmii.powah.block.furnator.FurnatorTile", remap = false)
abstract class FurnatorMixin {
    @ModifyArg(method = "postTick", index = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lowmii/powah/lib/util/Ticker;setAll(D)V"))
    private double playpatches$matchMagmator(double fuel, @Local ItemStack stack) {
        return stack.is(Items.LAVA_BUCKET) ? 100_000 : fuel;
    }
}
