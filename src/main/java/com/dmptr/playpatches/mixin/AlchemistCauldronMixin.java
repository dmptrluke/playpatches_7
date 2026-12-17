package com.dmptr.playpatches.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronTile", remap = false)
abstract class AlchemistCauldronMixin {
    // The first ItemStack.split fills a slot. Containers.dropItemStack consumes the entire remainder.
    @Redirect(method = "tryMeltInput", at = @At(
        value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;m_41620_(I)Lnet/minecraft/world/item/ItemStack;",
        ordinal = 1
    ))
    private ItemStack playpatches$dropRemainingByproduct(ItemStack remainder, int count) {
        return remainder;
    }
}
