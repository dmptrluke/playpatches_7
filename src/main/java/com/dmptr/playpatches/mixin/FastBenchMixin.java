package com.dmptr.playpatches.mixin;

import com.dmptr.playpatches.ResultTransfer;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shadowsoffire.fastbench.util.CraftingInventoryExt;
import dev.shadowsoffire.fastbench.util.FastBenchUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FastBenchUtil.class, remap = false)
abstract class FastBenchMixin {
    // Check each newly assembled batch before either crafting callback runs.
    @Inject(method = "handleShiftCraft(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/inventory/Slot;Ldev/shadowsoffire/fastbench/util/CraftingInventoryExt;Lnet/minecraft/world/inventory/ResultContainer;Ldev/shadowsoffire/fastbench/util/FastBenchUtil$OutputMover;)Lnet/minecraft/world/item/ItemStack;", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;m_41619_()Z"), cancellable = true)
    private static void playpatches$checkBatch(Player player, AbstractContainerMenu menu, Slot output,
        CraftingInventoryExt grid, ResultContainer result, FastBenchUtil.OutputMover mover,
        CallbackInfoReturnable<ItemStack> cir, @Local(index = 8) ItemStack batch) {
        int first = menu instanceof InventoryMenu ? 9 : 10;
        if (!(menu instanceof InventoryMenu || menu instanceof CraftingMenu) || ResultTransfer.fits(menu, first, batch)) return;
        grid.checkChanges = true;
        FastBenchUtil.slotChangedCraftingGrid(player.level(), player, grid, result);
        cir.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(method = "lambda$handleShiftCraft$0", at = @At("HEAD"), cancellable = true)
    private static void playpatches$moveBatch(int first, int end, AbstractContainerMenu menu, ItemStack stack,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (end - first == 36 && (menu instanceof InventoryMenu || menu instanceof CraftingMenu)) {
            cir.setReturnValue(!ResultTransfer.move(menu, first, stack));
        }
    }
}
