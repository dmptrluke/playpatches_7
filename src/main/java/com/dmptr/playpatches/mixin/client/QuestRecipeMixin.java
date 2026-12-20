package com.dmptr.playpatches.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiRecipeManager;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "dev.tysontheember.embersquesting.compat.emi.EmiRecipes", remap = false)
abstract class QuestRecipeMixin {
    // JEMI can expose the same ID in two categories. Keep the quest's hint for wrapped recipes too.
    @ModifyReturnValue(method = "lambda$byId$2", at = @At("RETURN"))
    private static Optional<EmiRecipe> playpatches$matchWrapped(Optional<EmiRecipe> direct, EmiRecipeManager manager,
                                                               ResourceLocation id, EmiRecipeCategory category) {
        if (direct.isPresent()) return direct;
        String path = "/" + id.getNamespace() + "/" + id.getPath();
        return manager.getRecipes(category).stream().filter(recipe -> {
            var wrapped = recipe.getId();
            return wrapped != null && wrapped.getPath().equals(path)
                && (wrapped.getNamespace().equals("jei") || wrapped.getNamespace().equals("toomanyrecipeviewers"));
        }).findFirst();
    }
}
