package com.dmptr.playpatches.mixin;

import com.teamabnormals.autumnity.core.registry.AutumnityItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.teamabnormals.autumnity.core.other.AutumnityEvents", remap = false)
abstract class AutumnityEventsMixin {
    @Shadow @Final private static AttributeModifier KNOCKBACK_MODIFIER;

    // Even removing an absent modifier invalidates the cached attribute value.
    @Inject(method = "onSnailShellChestplateSneak", at = @At("HEAD"), cancellable = true)
    private static void playpatches$checkShellBonus(LivingTickEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof Player entity)) {
            ci.cancel();
            return;
        }

        boolean eligible = entity.isShiftKeyDown()
            && entity.getItemBySlot(EquipmentSlot.CHEST).getItem() == AutumnityItems.SNAIL_SHELL_CHESTPLATE.get();
        if (entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE).hasModifier(KNOCKBACK_MODIFIER) == eligible) {
            ci.cancel();
        }
    }
}
