package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.TroughSearch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.automation.module.FeedingTroughModule$TroughPointer", remap = false)
abstract class TroughPointerMixin {
    // Both temptation paths call find only after the discovery roll and a cache miss.
    @Inject(method = "find", at = @At("HEAD"), cancellable = true)
    private static void playpatches$waitAfterMiss(ServerLevel level, Animal animal, Ingredient food,
                                                 CallbackInfoReturnable<?> cir) {
        if (((TroughSearch) animal).playpatches$waitingForTrough()) cir.setReturnValue(null);
    }

    @Inject(method = "find", at = @At("RETURN"))
    private static void playpatches$rememberMiss(ServerLevel level, Animal animal, Ingredient food,
                                                CallbackInfoReturnable<?> cir) {
        if (cir.getReturnValue() == null) ((TroughSearch) animal).playpatches$missedTrough();
    }
}
