package com.dmptr.playpatches.mixin;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "cofh.thermal.lib.common.item.FluidContainerItemAugmentable", remap = false)
abstract class FluidContainerItemAugmentableMixin {
    @Unique
    private static final ResourceLocation PLAYPATCHES_AMPLIFIER = ResourceLocation.parse("thermal:potion_amplifier_augment");

    @Inject(method = "validAugment", at = @At("HEAD"), cancellable = true)
    private void playpatches$rejectQuiverAmplifier(ItemStack container, ItemStack augment, List<ItemStack> installed,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if (container.getItem() instanceof PotionQuiverAccessor
                && PLAYPATCHES_AMPLIFIER.equals(ForgeRegistries.ITEMS.getKey(augment.getItem()))) {
            cir.setReturnValue(false);
        }
    }
}
