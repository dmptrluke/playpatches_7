package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.CleaverTarget;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntity.class)
abstract class CleaverTargetMixin implements CleaverTarget {
    // The victim's next tick ends suppression, even when the attacker ticks first.
    @Unique private long playpatches$cleaverTick = Long.MIN_VALUE;

    @Override
    public void playpatches$markCleaverHit() {
        playpatches$cleaverTick = ((LivingEntity) (Object) this).tickCount;
    }

    @Override
    public boolean playpatches$hitByCleaver() {
        return playpatches$cleaverTick == ((LivingEntity) (Object) this).tickCount;
    }
}
