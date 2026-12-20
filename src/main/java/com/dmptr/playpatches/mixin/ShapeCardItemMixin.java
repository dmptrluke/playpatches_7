package com.dmptr.playpatches.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.modules.builder.items.ShapeCardItem", remap = false)
abstract class ShapeCardItemMixin {
    // The Builder checks this before starting or resuming a scan, including for existing cards.
    @Inject(method = "getBuilderOffsetError", at = @At("HEAD"), cancellable = true)
    private static void playpatches$disableExcavation(ItemStack card, CallbackInfoReturnable<String> cir) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(card.getItem());
        if (id != null && id.getNamespace().equals("rftoolsbuilder")
            && (id.getPath().startsWith("shape_card_quarry") || id.getPath().equals("shape_card_void"))) {
            cir.setReturnValue("Quarry and Void Shape Cards are disabled in PlayPack.");
        }
    }
}
