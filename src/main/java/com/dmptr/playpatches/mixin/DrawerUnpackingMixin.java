package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.DrawerHandler;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.simibubi.create.impl.unpacking.DefaultUnpackingHandler", remap = false)
abstract class DrawerUnpackingMixin {
    @Inject(method = "unpack", at = @At("HEAD"), cancellable = true)
    private void playpatches$unpackDrawers(Level level, BlockPos position, BlockState state, Direction side,
            List<ItemStack> items, PackageOrderWithCrafts order, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        var target = level.getBlockEntity(position);
        if (target != null && target.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null) instanceof DrawerHandler drawers) {
            cir.setReturnValue(drawers.playpatches$unpack(items, simulate));
        }
    }
}
