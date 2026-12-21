package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.RadiationCache;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntity.class)
abstract class RadiationCacheMixin implements RadiationCache {
    @Unique private LazyOptional<?> playpatches$radiation;

    @Override
    public LazyOptional<?> playpatches$radiation(Capability<?> radiation) {
        // Forge invalidates the handle on removal. A revived entity needs a fresh lookup.
        if (playpatches$radiation == null || !playpatches$radiation.isPresent()) {
            playpatches$radiation = ((LivingEntity) (Object) this).getCapability(radiation);
        }
        return playpatches$radiation;
    }
}
