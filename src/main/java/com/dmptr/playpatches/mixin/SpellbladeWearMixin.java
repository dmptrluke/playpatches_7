package com.dmptr.playpatches.mixin;

import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.tools.item.IModifiable;

@Mixin(targets = "io.redspace.ironsspellbooks.player.ServerPlayerEvents", remap = false)
abstract class SpellbladeWearMixin {
    @Redirect(method = "onLivingEquipmentChangeEvent", at = @At(value = "INVOKE",
        target = "Lio/redspace/ironsspellbooks/api/util/Utils;isSameItemSameComponentsIgnoreDurability(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean playpatches$ignoreOverslimeWear(ItemStack from, ItemStack to) {
        if (Utils.isSameItemSameComponentsIgnoreDurability(from, to)) return true;
        return from.getItem() instanceof IModifiable && from.is(to.getItem())
            && Utils.isSameItemSameComponentsIgnoreDurability(playpatches$withoutWear(from), playpatches$withoutWear(to));
    }

    @Unique
    private static ItemStack playpatches$withoutWear(ItemStack item) {
        var copy = item.copy();
        var tag = copy.getTag();
        if (tag != null) {
            tag.getCompound("tic_persistent").remove("tconstruct:overslime");
            if (!tag.getBoolean("tic_broken")) tag.remove("tic_broken");
        }
        return copy;
    }
}
