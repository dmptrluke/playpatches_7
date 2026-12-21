package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.TroughSearch;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Animal.class)
abstract class TroughSearchMixin implements TroughSearch {
    @Unique private long playpatches$nextTroughSearch;

    @Override
    public boolean playpatches$waitingForTrough() {
        return ((Animal) (Object) this).level().getGameTime() < playpatches$nextTroughSearch;
    }

    @Override
    public void playpatches$missedTrough() {
        playpatches$nextTroughSearch = ((Animal) (Object) this).level().getGameTime() + 100;
    }
}
