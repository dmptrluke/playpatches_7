package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraftforge.event.entity.living.LivingEvent.LivingVisibilityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "slimeknights.tconstruct.world.WorldEvents", remap = false)
abstract class TinkerHeadVisibilityMixin {
    // All Tinker heads use this item type. Ordinary helmets can skip the scan of registered heads.
    @Inject(method = "livingVisibility", at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipOrdinaryHelmets(LivingVisibilityEvent event, CallbackInfo ci) {
        if (!(event.getEntity().getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof StandingAndWallBlockItem)) {
            ci.cancel();
        }
    }
}
