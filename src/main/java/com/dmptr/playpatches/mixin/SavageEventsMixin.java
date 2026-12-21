package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.CleaverTarget;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.teamabnormals.savage_and_ravage.core.other.SREvents", remap = false)
abstract class SavageEventsMixin {
    @Redirect(method = "onAttackEntity", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/nbt/CompoundTag;m_128379_(Ljava/lang/String;Z)V"))
    private static void playpatches$markSweep(CompoundTag tag, String key, boolean value, AttackEntityEvent event) {
        ((CleaverTarget) event.getTarget()).playpatches$markCleaverHit();
    }

    @Inject(method = "onLivingKnockback", at = @At("HEAD"), cancellable = true)
    private static void playpatches$checkSweep(LivingKnockBackEvent event, CallbackInfo ci) {
        if (((CleaverTarget) event.getEntity()).playpatches$hitByCleaver()) event.setCanceled(true);
        ci.cancel();
    }

    @Inject(method = "livingUpdate", at = @At("HEAD"), cancellable = true)
    private static void playpatches$checkWearer(LivingTickEvent event, CallbackInfo ci) {
        // Raiders still need celebration and Evoker shield timers.
        if (!(event.getEntity() instanceof Player) && !(event.getEntity() instanceof Raider)) ci.cancel();
    }

    @Inject(method = "maskCanMakeInvisible", at = @At("HEAD"), cancellable = true)
    private static void playpatches$playerMask(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof Player)) cir.setReturnValue(false);
    }
}
