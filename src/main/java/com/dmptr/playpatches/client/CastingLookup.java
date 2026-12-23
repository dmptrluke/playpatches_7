package com.dmptr.playpatches.client;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.jemi.JemiRecipe;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.recipe.casting.DisplayCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.IDisplayableCastingRecipe;

import java.util.ArrayList;
import java.util.List;

public final class CastingLookup {
    private CastingLookup() {}

    public static List<EmiRecipe> focus(List<EmiRecipe> recipes, EmiStack stack, boolean output) {
        List<EmiRecipe> focused = null;
        for (int i = 0; i < recipes.size(); i++) {
            if (!(recipes.get(i) instanceof JemiRecipe<?> wrapped)
                || !(wrapped.recipe instanceof DisplayCastingRecipe casting)
                || !casting.linkFluidsToOutput() || casting.getOutputs().size() < 2) continue;

            var match = filter(casting, stack, output);
            if (match == casting) continue;

            if (focused == null) focused = new ArrayList<>(recipes);
            focused.set(i, wrap(wrapped, match));
        }
        return focused == null ? recipes : focused;
    }

    // Tinkers links each result to the fluid at the same index. Composite casts also link the input part.
    private static IDisplayableCastingRecipe filter(DisplayCastingRecipe recipe, EmiStack stack, boolean output) {
        var casts = recipe.getCastItems();
        var fluids = recipe.getFluids();
        var results = recipe.getOutputs();
        boolean composite = recipe.linkCastToOutput();
        if (fluids.size() != results.size() || (composite && casts.size() != results.size())) return recipe;

        var matchedCasts = new ArrayList<ItemStack>();
        var matchedFluids = new ArrayList<FluidStack>();
        var matchedResults = new ArrayList<ItemStack>();
        for (int i = 0; i < results.size(); i++) {
            var fluid = fluids.get(i);
            boolean matches = output
                ? EmiStack.of(results.get(i)).isEqual(stack)
                : EmiStack.of(fluid.getFluid(), fluid.getTag()).isEqual(stack)
                    || (composite && EmiStack.of(casts.get(i)).isEqual(stack));
            if (!matches) continue;

            if (composite) matchedCasts.add(casts.get(i));
            matchedFluids.add(fluid);
            matchedResults.add(results.get(i));
        }
        if (matchedResults.isEmpty() || matchedResults.size() == results.size()) return recipe;

        return DisplayCastingRecipe.type(recipe.getType()).id(recipe.getRecipeId())
            .casts(composite ? matchedCasts : casts).consumed(recipe.isConsumed())
            .fluids(matchedFluids).results(matchedResults).materialCasting(composite)
            .coolingTime(recipe.getCoolingTime(matchedFluids.get(0))).build();
    }

    @SuppressWarnings("unchecked")
    private static EmiRecipe wrap(JemiRecipe<?> original, IDisplayableCastingRecipe casting) {
        var category = (IRecipeCategory<IDisplayableCastingRecipe>) original.category;
        var focused = new JemiRecipe<>(original.getCategory(), category, casting);
        focused.allowTree = original.allowTree;
        return focused;
    }
}
