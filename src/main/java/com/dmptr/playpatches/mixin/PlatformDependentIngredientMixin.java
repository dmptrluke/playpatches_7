package com.dmptr.playpatches.mixin;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "net.valhelsia.valhelsia_core.api.common.item.ingredient.forge.PlatformDependentIngredientImpl", remap = false)
abstract class PlatformDependentIngredientMixin extends AbstractIngredient {
    @Shadow @Final private Ingredient forgeValue;

    // The wrapper has no values of its own. KubeJS drops empty keys from shaped recipes.
    @Override
    public boolean isEmpty() {
        return forgeValue.isEmpty();
    }
}
