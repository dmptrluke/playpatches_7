package com.dmptr.playpatches.mixin.client;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.jemi.impl.JemiIngredientAcceptor;
import dev.emi.emi.jemi.impl.JemiRecipeLayoutBuilder;
import dev.emi.emi.jemi.impl.JemiTooltipBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidgetBuilder;
import mezz.jei.library.gui.recipes.RecipeLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;
import java.util.Optional;

@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.JemiRecipe", remap = false)
abstract class JemiRecipeMixin {
    @Shadow public EmiRecipeCategory recipeCategory;

    // Tool assembly adds an invisible search entry covering all parts. EMI counts it as another input.
    @Redirect(method = "<init>", at = @At(
        value = "FIELD", target = "Ldev/emi/emi/jemi/impl/JemiRecipeLayoutBuilder;ingredients:Ljava/util/List;"
    ))
    private List<JemiIngredientAcceptor> playpatches$toolParts(JemiRecipeLayoutBuilder layout) {
        if (!recipeCategory.getId().toString().equals("tconstruct:tool_recipes")) return layout.ingredients;
        return layout.slots.stream().map(slot -> slot.acceptor).toList();
    }

    // Tinkers uses slot-aware widgets that EMI's extras builder cannot construct.
    // Reuse the JEI layout that EMI already created for this recipe's slots.
    @Inject(method = "addWidgets", at = @At(
        value = "NEW", target = "dev/emi/emi/jemi/impl/extras/JemiRecipeExtrasBuilder"
    ), cancellable = true, locals = LocalCapture.CAPTURE_FAILHARD)
    private void playpatches$addTinkersWidgets(WidgetHolder holder, CallbackInfo ci, Optional<?> drawable) {
        if (!(drawable.orElse(null) instanceof RecipeLayout<?> layout)) return;
        if (!layout.getRecipeCategory().getRecipeType().getUid().getNamespace().equals("tconstruct")) return;

        layout.ensureRecipeExtrasAreCreated();
        for (var widget : ((JeiRecipeLayoutAccessor) layout).playpatches$widgets()) {
            var position = widget.getPosition();
            int x = position.x();
            int y = position.y();
            int width = widget instanceof IRecipeWidgetBuilder<?> builder ? builder.getWidth() : 0;
            int height = widget instanceof IRecipeWidgetBuilder<?> builder ? builder.getHeight() : 0;

            holder.addDrawable(x, y, width, height, (graphics, mouseX, mouseY, delta) ->
                widget.drawWidget(graphics, mouseX - x, mouseY - y)
            ).tooltip((mouseX, mouseY) -> {
                var tooltip = new JemiTooltipBuilder();
                widget.getTooltip(tooltip, mouseX - x, mouseY - y);
                return tooltip.tooltip;
            });
        }
        ci.cancel();
    }
}
