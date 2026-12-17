package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.SpellbladeAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

@Pseudo
@Mixin(targets = "com.snackpirate.constructscasting.modifiers.SpellbladeModifier", remap = false)
abstract class SpellbladeModifierMixin {
    // Spellblade calls initiateCast only after Iron's accepts this swing's cast.
    @Inject(method = "beforeMeleeHit", at = @At(
        value = "INVOKE",
        target = "Lio/redspace/ironsspellbooks/api/magic/MagicData;initiateCast(" +
            "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;II" +
            "Lio/redspace/ironsspellbooks/api/spells/CastSource;Ljava/lang/String;)V",
        shift = At.Shift.AFTER
    ))
    private void playpatches$recordCast(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                        float damage, float baseKnockback, float knockback, CallbackInfoReturnable<Float> cir) {
        ((SpellbladeAttack) context).playpatches$markSpellCast();
    }

    @Inject(method = "afterMeleeHit", at = @At("HEAD"), cancellable = true)
    private void playpatches$keepNormalImmunity(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                                float damageDealt, CallbackInfo ci) {
        if (!((SpellbladeAttack) context).playpatches$didCastSpell()) ci.cancel();
    }
}
