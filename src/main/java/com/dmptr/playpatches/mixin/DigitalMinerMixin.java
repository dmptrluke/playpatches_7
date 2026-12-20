package com.dmptr.playpatches.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import mekanism.api.Upgrade;
import mekanism.api.math.FloatingLong;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mekanism.common.tile.machine.TileEntityDigitalMiner", remap = false)
abstract class DigitalMinerMixin {
    @Unique private static final String TARGET = "playpatches:miner_target";
    @Shadow private int delay;
    @Shadow private boolean initCalc;

    // The first server tick calls reset to rebuild the search after loading a save.
    @Inject(method = "reset", at = @At("HEAD"))
    private void playpatches$clearTarget(CallbackInfo ci) {
        if (initCalc) {
            delay = 0;
            ((TileEntityDigitalMiner) (Object) this).getPersistentData().remove(TARGET);
        }
    }

    // Let Mekanism select and revalidate the actual block, including for inverted filters.
    // Wait before the Forge break event so it fires only once, at completion.
    @Inject(method = "tryMineBlock", cancellable = true, at = @At(value = "INVOKE",
        target = "Lmekanism/common/tile/machine/TileEntityDigitalMiner;canMine(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)Z"))
    private void playpatches$timeTarget(CallbackInfo ci, @Local(ordinal = 1) BlockPos pos, @Local BlockState state) {
        TileEntityDigitalMiner miner = (TileEntityDigitalMiner) (Object) this;
        CompoundTag data = miner.getPersistentData();
        boolean diamond = state.is(Tags.Blocks.ORES_DIAMOND);
        if (data.contains(TARGET)) {
            CompoundTag target = data.getCompound(TARGET);
            data.remove(TARGET);
            if (target.getLong("pos") == pos.asLong() && target.getBoolean("diamond") == diamond) {
                return;
            }
        }

        CompoundTag target = new CompoundTag();
        target.putLong("pos", pos.asLong());
        target.putBoolean("diamond", diamond);
        data.put(TARGET, target);
        int ticks = diamond ? 2400 : 600 - 50 * miner.getComponent().getUpgrades(Upgrade.SPEED);
        delay = ticks - 1; // The selection tick counts towards the operation.
        ci.cancel();
    }

    // Keep the target's countdown. Zero selects the next block on the next powered tick.
    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "INVOKE",
        target = "Lmekanism/common/tile/machine/TileEntityDigitalMiner;getDelay()I"))
    private int playpatches$keepCountdown(int original) {
        if (delay == 0) {
            ((TileEntityDigitalMiner) (Object) this).getPersistentData().remove(TARGET);
        }
        return delay;
    }

    // Charge only Mekanism's usual number of ticks, at the end of the operation.
    // An underpowered miner must still fail the normal power check while waiting.
    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "INVOKE",
        target = "Lmekanism/common/capabilities/energy/MinerEnergyContainer;getEnergyPerTick()Lmekanism/api/math/FloatingLong;"))
    private FloatingLong playpatches$miningCost(FloatingLong cost) {
        TileEntityDigitalMiner miner = (TileEntityDigitalMiner) (Object) this;
        if ((delay == 0 || delay > miner.getDelay()) && miner.getEnergyContainer().getEnergy().greaterOrEqual(cost)) {
            // No energy is extracted to mark the chunk dirty during these ticks.
            miner.markForSave();
            return FloatingLong.ZERO;
        }
        return cost;
    }
}
