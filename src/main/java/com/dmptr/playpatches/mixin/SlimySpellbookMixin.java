package com.dmptr.playpatches.mixin;

import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import top.theillusivec4.curios.api.SlotContext;

@Mixin(targets = "com.snackpirate.constructscasting.items.ModifiableSpellbookItem", remap = false)
abstract class SlimySpellbookMixin implements com.dmptr.playpatches.SlimySpellbook {
    @Shadow public abstract ToolDefinition getToolDefinition();
    @Shadow public abstract void initializeSpellContainer(ItemStack stack);

    @Override
    public void playpatches$initialize(ItemStack stack) {
        ToolStack.ensureInitialized(stack, getToolDefinition());
        initializeSpellContainer(stack);
    }

    @Inject(method = "getAttributeModifiers", at = @At("HEAD"))
    private void playpatches$prepareStats(SlotContext slot, UUID uuid, ItemStack stack, CallbackInfoReturnable<?> cir) {
        ToolStack.ensureInitialized(stack, getToolDefinition());
    }

    // Resizing truncates the array. Keep overfull books intact until the player removes enough spells.
    @Redirect(method = "initializeSpellContainer", at = @At(value = "INVOKE",
        target = "Lio/redspace/ironsspellbooks/api/spells/ISpellContainerMutable;setMaxSpellCount(I)V"))
    private void playpatches$resize(ISpellContainerMutable spells, int size) {
        if (spells.getActiveSpellCount() > size) return;
        for (var slot : spells.getActiveSpells()) {
            if (slot.index() < size) continue;
            spells.removeSpellAtIndex(slot.index());
            if (!spells.addSpell(slot.getSpell(), slot.getLevel(), slot.isLocked())) {
                spells.addSpellAtIndex(slot.getSpell(), slot.getLevel(), slot.index(), slot.isLocked());
                return;
            }
        }
        spells.setMaxSpellCount(size);
    }
}
