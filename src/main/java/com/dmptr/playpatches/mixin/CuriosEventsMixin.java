package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.CuriosApi;

@Mixin(targets = "top.theillusivec4.curios.common.event.CuriosEventHandler", remap = false)
abstract class CuriosEventsMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void playpatches$skipSlotlessMobs(LivingTickEvent event, CallbackInfo ci) {
        var entity = event.getEntity();
        if (!(entity instanceof Player) && CuriosApi.getEntitySlots(entity).isEmpty()) ci.cancel();
    }
}
