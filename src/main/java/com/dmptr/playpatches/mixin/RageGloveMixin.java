package com.dmptr.playpatches.mixin;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "it.hurts.sskirillss.relics.items.relics.hands.RageGloveItem$Events", remap = false)
abstract class RageGloveMixin {
    @Inject(method = "onLivingHurt", at = @At("HEAD"), cancellable = true)
    private static void playpatches$ignorePractice(LivingHurtEvent event, CallbackInfo ci) {
        if ("dummmmmmy:target_dummy".equals(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType())))) {
            ci.cancel();
        }
    }

    // The handler pre-increments this value before storing it and calculating damage.
    @ModifyVariable(method = "onLivingHurt", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private static int playpatches$limitRage(int stacks) {
        return Math.min(stacks, 49);
    }
}
