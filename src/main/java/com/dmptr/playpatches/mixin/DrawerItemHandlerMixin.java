package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.DrawerHandler;
import com.dmptr.playpatches.DrawerDelivery;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawerGroup;
import com.jaquadro.minecraft.storagedrawers.block.tile.PlatformBlockEntityController;
import com.jaquadro.minecraft.storagedrawers.capabilities.PlatformDrawerItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.jaquadro.minecraft.storagedrawers.capabilities.DrawerItemHandler", remap = false)
abstract class DrawerItemHandlerMixin implements DrawerHandler {
    @Shadow @Final private IDrawerGroup group;
    @Shadow @Final private Direction side;
    @Shadow protected abstract boolean isSuspended();

    @Override
    public boolean playpatches$unpack(List<ItemStack> items, boolean simulate) {
        return group.isGroupValid() && !isSuspended() && DrawerDelivery.unpack(group, side, items, simulate);
    }

    @Override
    public boolean playpatches$isController() {
        return getClass().equals(PlatformDrawerItemHandler.class) && group instanceof PlatformBlockEntityController;
    }

    // Controllers have no drawer attributes. Each attached drawer checks its own suspension state.
    @Inject(method = "isSuspended", at = @At("HEAD"), cancellable = true)
    private void playpatches$skipControllerLookup(CallbackInfoReturnable<Boolean> cir) {
        if (playpatches$isController()) cir.setReturnValue(false);
    }
}
