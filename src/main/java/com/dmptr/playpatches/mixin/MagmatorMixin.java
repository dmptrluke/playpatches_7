package com.dmptr.playpatches.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import owmii.powah.api.PowahAPI;
import owmii.powah.block.magmator.MagmatorTile;
import owmii.powah.lib.logistics.energy.Energy;

@Mixin(value = MagmatorTile.class, remap = false)
abstract class MagmatorMixin {
    @Shadow @Final protected Energy buffer;

    // Powah's old energy_buffer keys are a second copy of the output store.
    @Redirect(method = "readSync", at = @At(value = "INVOKE",
        target = "Lowmii/powah/lib/logistics/energy/Energy;read(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;ZZ)Lowmii/powah/lib/logistics/energy/Energy;"))
    private Energy playpatches$readFuel(Energy output, CompoundTag tag, String key, boolean capacity, boolean io) {
        return buffer.read(tag, "playpatches_fuel", true, false);
    }

    @Redirect(method = "writeSync", at = @At(value = "INVOKE",
        target = "Lowmii/powah/lib/logistics/energy/Energy;write(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;ZZ)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag playpatches$writeFuel(Energy output, CompoundTag tag, String key, boolean capacity, boolean io) {
        return buffer.write(tag, "playpatches_fuel", true, false);
    }

    // Replace the fixed 100 mB priming step. Keep Powah's output, redstone and sync logic.
    @Redirect(method = "postTick", at = @At(value = "INVOKE",
        target = "Lowmii/powah/lib/logistics/energy/Energy;isEmpty()Z"))
    private boolean playpatches$prepareFuel(Energy fuel) {
        var tile = (MagmatorTile) (Object) this;
        long required = Math.min(tile.getGeneration(), tile.getEnergy().getEmpty()) - fuel.getStored();
        var tank = tile.getTank();
        if (required > 0 && !tank.isEmpty()) {
            int heat = PowahAPI.getMagmaticFluidHeat(tank.getFluid().getFluid());
            if (heat > 0) {
                long amount = Math.min(tank.getFluidAmount(), (required * 100 + heat - 1) / heat);
                long stored = fuel.getStored() + amount * heat / 100;
                fuel.setCapacity(stored);
                fuel.setStored(stored);
                tank.drain(amount, false);
            }
        }
        return false;
    }

    @ModifyExpressionValue(method = "postTick", at = @At(value = "INVOKE",
        target = "Lowmii/powah/block/magmator/MagmatorTile;getGeneration()J"))
    private long playpatches$limitToRoom(long rating) {
        return Math.min(rating, ((MagmatorTile) (Object) this).getEnergy().getEmpty());
    }
}
