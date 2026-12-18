package com.dmptr.playpatches.mixin.client;

import mezz.jei.api.ingredients.ITypedIngredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.stream.Stream;

@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.impl.JemiRecipeSlot", remap = false)
abstract class JemiRecipeSlotMixin {
    @Shadow public abstract Stream<ITypedIngredient<?>> getAllIngredients();

    // JEI 15.75 uses the list form when counting ingredients for transfers.
    public List<ITypedIngredient<?>> getAllIngredientsList() {
        return getAllIngredients().toList();
    }
}
