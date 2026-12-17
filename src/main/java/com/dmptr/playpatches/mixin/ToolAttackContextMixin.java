package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.SpellbladeAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.tools.context.ToolAttackContext", remap = false)
abstract class ToolAttackContextMixin implements SpellbladeAttack {
    @Unique
    private boolean playpatches$spellCast;

    @Override
    public void playpatches$markSpellCast() {
        playpatches$spellCast = true;
    }

    @Override
    public boolean playpatches$didCastSpell() {
        return playpatches$spellCast;
    }
}
