package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.CastingLookup;
import com.dmptr.playpatches.client.EmiAdminControls;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.emi.emi.api.EmiApi", remap = false)
abstract class EmiApiMixin {
    @Inject(method = "isCheatMode", at = @At("HEAD"), cancellable = true)
    private static void playpatches$sessionCheats(CallbackInfoReturnable<Boolean> cir) {
        Boolean enabled = EmiAdminControls.cheatOverride();
        if (enabled != null) cir.setReturnValue(enabled);
    }

    @ModifyReturnValue(method = "pruneSources", at = @At("RETURN"))
    private static List<EmiRecipe> playpatches$castingRecipes(List<EmiRecipe> recipes, List<EmiRecipe> all,
                                                             EmiStack output) {
        return CastingLookup.focus(recipes, output, true);
    }

    @ModifyReturnValue(method = "pruneUses", at = @At("RETURN"))
    private static List<EmiRecipe> playpatches$castingUses(List<EmiRecipe> recipes, List<EmiRecipe> all,
                                                          EmiIngredient input) {
        var stacks = input.getEmiStacks();
        return stacks.size() == 1 ? CastingLookup.focus(recipes, stacks.get(0), false) : recipes;
    }
}
