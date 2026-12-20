package com.dmptr.playpatches.mixin.client;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.common.gui.JeiTooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.widget.JemiSlotWidget", remap = false)
abstract class JemiSlotWidgetMixin {
    // Tinkers edits JEI's live tooltip lines. EMI's builder only supports appending them.
    @Redirect(method = "addTooltip", at = @At(value = "INVOKE",
        target = "Lmezz/jei/api/gui/ingredient/IRecipeSlotRichTooltipCallback;onRichTooltip(Lmezz/jei/api/gui/ingredient/IRecipeSlotView;Lmezz/jei/api/gui/builder/ITooltipBuilder;)V"))
    private static void playpatches$richTooltip(IRecipeSlotRichTooltipCallback callback, IRecipeSlotView slot,
                                                ITooltipBuilder emi) {
        var tooltip = new JeiTooltip();
        callback.onRichTooltip(slot, tooltip);
        for (var line : tooltip.getLines()) {
            line.ifLeft(emi::add).ifRight(emi::add);
        }
    }
}
