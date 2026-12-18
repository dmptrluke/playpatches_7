package com.dmptr.playpatches.mixin;

import mekanism.api.Upgrade;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.config.MekanismConfig;
import mekanism.common.tile.interfaces.IUpgradeTile;
import mekanism.common.util.MekanismUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "mekanism.common.tile.machine.TileEntityChemicalInfuser",
    "mekanism.common.tile.machine.TileEntityChemicalWasher",
    "mekanism.common.tile.machine.TileEntityIsotopicCentrifuge",
    "mekanism.common.tile.machine.TileEntityPigmentMixer",
    "mekanism.common.tile.machine.TileEntityRotaryCondensentrator"
}, remap = false)
abstract class ChemicalMachineUpgradesMixin {
    @Shadow(remap = false) private int baselineMaxOperations;
    @Shadow(remap = false) private MachineEnergyContainer<?> energyContainer;

    // These machines pay for every parallel operation. Keep all eight speed steps useful and
    // limit the cost per operation to twice the base cost with matching Energy upgrades.
    @Inject(method = "recalculateUpgrades", at = @At("TAIL"))
    private void playpatches$scaleChemicalProcessing(Upgrade upgrade, CallbackInfo ci) {
        if (upgrade != Upgrade.SPEED && upgrade != Upgrade.ENERGY) {
            return;
        }

        IUpgradeTile tile = (IUpgradeTile) this;
        double speed = MekanismUtils.fractionUpgrades(tile, Upgrade.SPEED);
        double energy = MekanismUtils.fractionUpgrades(tile, Upgrade.ENERGY);
        baselineMaxOperations = (int) Math.round(Math.pow(128, speed));

        double cost = Math.pow(2, speed) * Math.pow(MekanismConfig.general.maxUpgradeMultiplier.get(), speed - energy);
        energyContainer.setEnergyPerTick(energyContainer.getBaseEnergyPerTick().multiply(cost));
    }
}
