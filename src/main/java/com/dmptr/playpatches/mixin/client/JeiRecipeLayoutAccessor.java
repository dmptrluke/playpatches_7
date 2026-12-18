package com.dmptr.playpatches.mixin.client;

import mezz.jei.api.gui.widgets.IRecipeWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.library.gui.recipes.RecipeLayout", remap = false)
public interface JeiRecipeLayoutAccessor {
    @Accessor("allWidgets")
    List<IRecipeWidget> playpatches$widgets();
}
