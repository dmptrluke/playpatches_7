package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.tools.logic.ModifierEvents", remap = false)
abstract class TinkerModifierEventsMixin {
    @Inject(method = "onLivingTick", at = @At("HEAD"), cancellable = true)
    private static void playpatches$limitMagneticArmour(LivingTickEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof Player)) ci.cancel();
    }
}
