package com.dmptr.playpatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "cofh.thermal.innovation.common.item.PotionQuiverItem", remap = false)
public interface PotionQuiverAccessor {
    @Accessor("fluidPerUse")
    int playpatches$fluidPerUse();
}
