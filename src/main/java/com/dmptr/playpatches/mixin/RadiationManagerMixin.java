package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.RadiationCache;
import com.google.common.collect.Table;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import mekanism.common.lib.radiation.RadiationManager.LevelAndMaxMagnitude;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static mekanism.common.lib.radiation.RadiationManager.BASELINE;

@Pseudo
@Mixin(targets = "mekanism.common.lib.radiation.RadiationManager", remap = false)
abstract class RadiationManagerMixin {
    @Shadow @Final private Table<?, ?, ?> radiationTable;

    @WrapOperation(method = "updateEntityRadiation", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;getCapability(Lnet/minecraftforge/common/capabilities/Capability;)Lnet/minecraftforge/common/util/LazyOptional;"))
    private LazyOptional<?> playpatches$cachedDose(LivingEntity entity, Capability<?> radiation,
                                                   Operation<LazyOptional<?>> original) {
        if (entity instanceof Player) return original.call(entity, radiation);
        return ((RadiationCache) entity).playpatches$radiation(radiation);
    }

    @Inject(method = "getRadiationLevelAndMaxMagnitude(Lmekanism/api/Coord4D;)"
        + "Lmekanism/common/lib/radiation/RadiationManager$LevelAndMaxMagnitude;",
        at = @At("HEAD"), cancellable = true)
    private void playpatches$checkSources(CallbackInfoReturnable<LevelAndMaxMagnitude> ci) {
        if (radiationTable.isEmpty()) {
            ci.setReturnValue(new LevelAndMaxMagnitude(BASELINE, BASELINE));
        }
    }
}
