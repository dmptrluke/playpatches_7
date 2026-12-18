package com.dmptr.playpatches.mixin.client;

import dev.emi.emi.api.stack.EmiStack;
import mezz.jei.api.ingredients.IIngredientType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.JemiUtil", remap = false)
abstract class JemiUtilMixin {
    // JEI allows empty entries in ingredient lists, including Tinkers' entity melting and severing recipes.
    @Inject(
        method = "getStack(Lmezz/jei/api/ingredients/IIngredientType;Ljava/lang/Object;)Ldev/emi/emi/api/stack/EmiStack;",
        at = @At("HEAD"), cancellable = true
    )
    private static void playpatches$emptyIngredient(IIngredientType<?> type, Object value,
                                                   CallbackInfoReturnable<EmiStack> cir) {
        if (value == null) cir.setReturnValue(EmiStack.EMPTY);
    }
}
