package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.SlimySpellbook;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.recipe.casting.ICastingContainer;
import slimeknights.tconstruct.library.recipe.casting.ItemCastingRecipe;

@Mixin(value = ItemCastingRecipe.class, remap = false)
abstract class SpellbookCastingMixin {
    @Unique private static final ResourceLocation PLAYPATCHES_SLIMY_BOOK =
        ResourceLocation.parse("constructs_casting:smeltery/casting/tinkerers_spellbook");

    @Shadow public abstract ResourceLocation getRecipeId();

    @ModifyReturnValue(method = "matches", at = @At("RETURN"))
    private boolean playpatches$requirePlainBook(boolean matches, ICastingContainer input) {
        if (!matches || !PLAYPATCHES_SLIMY_BOOK.equals(getRecipeId())) return matches;
        var book = input.getStack();
        if (!book.hasTag()) return true;
        var tag = book.getTag();
        if (tag.size() != 1 || !ISpellContainer.isSpellContainer(book)) return false;
        var spells = ISpellContainer.get(book);
        return spells != null && spells.isEmpty() && !spells.isImproved() && spells.getMaxSpellCount() == 10;
    }

    @ModifyReturnValue(method = {"getOutput", "m_8043_"}, at = @At("RETURN"))
    private ItemStack playpatches$prepareBook(ItemStack result) {
        if (!(result.getItem() instanceof SlimySpellbook book)) return result;
        ItemStack stack = result.copy();
        book.playpatches$initialize(stack);
        return stack;
    }
}
