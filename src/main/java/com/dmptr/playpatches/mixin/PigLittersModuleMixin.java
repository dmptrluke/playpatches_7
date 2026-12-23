package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.tweaks.module.PigLittersModule", remap = false)
abstract class PigLittersModuleMixin {
    @ModifyConstant(method = "onEntityUpdate", constant = @Constant(classValue = Animal.class, ordinal = 0))
    private boolean playpatches$onlyPigsHaveGoldenCarrotData(Object entity, Class<?> type) {
        return entity instanceof Pig;
    }
}
