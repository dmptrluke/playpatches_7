package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.rosemods.windswept.core.other.events.WindsweptEntityEvents", remap = false)
abstract class WindsweptEntityEventsMixin {
    // The pack empties convert_to_chilled. Only player cloaking and client snow particles remain.
    @Inject(method = "onEntityTick", at = @At("HEAD"), cancellable = true)
    private static void playpatches$playerCloak(LivingTickEvent event, CallbackInfo ci) {
        var entity = event.getEntity();
        if (!entity.level().isClientSide && !(entity instanceof Player)) ci.cancel();
    }
}
