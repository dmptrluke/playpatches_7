package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.equipment.armor.DivingBootsItem", remap = false)
abstract class DivingBootsItemMixin {
    @Inject(method = "accellerateDescentUnderwater", at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipDryMobs(LivingTickEvent event, CallbackInfo ci) {
        // Create also maintains the player's HeavyBoots marker on land.
        var entity = event.getEntity();
        if (!(entity instanceof Player) && !entity.isInWater()) ci.cancel();
    }
}
