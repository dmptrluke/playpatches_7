package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "slimeknights.tconstruct.tools.logic.ModifierEvents", remap = false)
abstract class MobExperienceMixin {
    // The event starts at 1x. Only add the player's bonus above that baseline.
    @Redirect(method = "onExperienceDrop", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/player/Player;m_21133_(Lnet/minecraft/world/entity/ai/attributes/Attribute;)D"))
    private static double playpatches$experienceBonus(Player player, Attribute experience) {
        return player.getAttributeValue(experience) - 1;
    }
}
