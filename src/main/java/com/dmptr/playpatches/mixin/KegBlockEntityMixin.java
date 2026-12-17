package com.dmptr.playpatches.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Pseudo
@Mixin(targets = "umpaz.brewinandchewin.common.block.entity.KegBlockEntity", remap = false)
abstract class KegBlockEntityMixin {
    @Unique private static final int PLAYPATCHES_CONTAINER_SLOT = 4;
    @Unique private static final int PLAYPATCHES_OUTPUT_SLOT = 5;

    @Shadow @Final private FluidTank fluidTank;
    @Shadow @Final private ItemStackHandler inventory;

    // Both branches have validated the recipe and assembled the filled item, including potion data.
    // The original clamps use total capacity and force at least one transfer even when nothing fits.
    @Inject(method = "fluidExtract", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;m_14045_(III)I"),
        locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true, require = 2, allow = 2)
    private void playpatches$transferServings(ItemStack input, int limit, boolean inGui, boolean creative,
                                             CallbackInfoReturnable<List<ItemStack>> cir,
                                             Optional<KegPouringRecipeAccessor> match, boolean changed,
                                             List<ItemStack> outputs, ItemStack filled) {
        KegPouringRecipeAccessor recipe = match.orElseThrow();
        boolean fillingKeg = ItemStack.isSameItem(input, filled);
        ItemStack output = fillingKeg ? recipe.playpatches$getContainer(input) : filled;
        int serving = recipe.playpatches$servingSize();
        int available = fillingKeg ? fluidTank.getSpace() : fluidTank.getFluidAmount();
        int count = Math.min(Math.min(input.getCount(), limit), available / serving);

        // The slot handler keeps only the first stack. The recipe book uses the same method
        // with a separate input and sends all stacks directly to the player.
        if (inGui && input == inventory.getStackInSlot(PLAYPATCHES_CONTAINER_SLOT) && count > 0) {
            count -= inventory.insertItem(PLAYPATCHES_OUTPUT_SLOT, output.copyWithCount(count), true).getCount();
        }
        if (count <= 0) {
            cir.setReturnValue(List.of());
            return;
        }

        int amount = count * serving;
        if (fillingKeg) {
            FluidStack fluid = new FluidStack(recipe.playpatches$getFluid(input), amount);
            if (fluidTank.fill(fluid, FluidAction.SIMULATE) != amount) {
                cir.setReturnValue(List.of());
                return;
            }
            fluidTank.fill(fluid, FluidAction.EXECUTE);
        } else {
            fluidTank.drain(amount, FluidAction.EXECUTE);
        }

        cir.setReturnValue(playpatches$exchange(input, count, output.copyWithCount(count), creative));
    }

    // Portable tanks use a separate path. Keep the keg's fluid checks, but let Forge transfer
    // one container and return its updated contents instead of putting the input in both slots.
    @Inject(method = "fluidExtract", cancellable = true, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraftforge/fluids/capability/IFluidHandlerItem;getTankCapacity(I)I"))
    private void playpatches$fillContainer(ItemStack input, int limit, boolean inGui, boolean creative,
                                           CallbackInfoReturnable<List<ItemStack>> cir) {
        cir.setReturnValue(playpatches$transferContainer(input, limit, inGui, creative, false));
    }

    @Inject(method = "fluidExtract", cancellable = true, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraftforge/fluids/capability/IFluidHandlerItem;drain(" +
            "ILnet/minecraftforge/fluids/capability/IFluidHandler$FluidAction;)Lnet/minecraftforge/fluids/FluidStack;"))
    private void playpatches$emptyContainer(ItemStack input, int limit, boolean inGui, boolean creative,
                                            CallbackInfoReturnable<List<ItemStack>> cir) {
        cir.setReturnValue(playpatches$transferContainer(input, limit, inGui, creative, true));
    }

    @Unique
    private List<ItemStack> playpatches$transferContainer(ItemStack input, int limit, boolean inGui,
                                                         boolean creative, boolean fillingKeg) {
        if (limit <= 0) return List.of();

        if (inGui) {
            FluidActionResult preview = playpatches$moveFluid(input, fillingKeg, false);
            if (!preview.isSuccess() || !inventory.insertItem(PLAYPATCHES_OUTPUT_SLOT, preview.getResult(), true).isEmpty()) {
                return List.of();
            }
        }

        FluidActionResult transfer = playpatches$moveFluid(input, fillingKeg, true);
        if (!transfer.isSuccess()) return List.of();
        return playpatches$exchange(input, 1, transfer.getResult(), creative);
    }

    @Unique
    private FluidActionResult playpatches$moveFluid(ItemStack input, boolean fillingKeg, boolean execute) {
        return fillingKeg
            ? FluidUtil.tryEmptyContainer(input, fluidTank, fluidTank.getSpace(), null, execute)
            : FluidUtil.tryFillContainer(input, fluidTank, fluidTank.getFluidAmount(), null, execute);
    }

    @Unique
    private static List<ItemStack> playpatches$exchange(ItemStack input, int count, ItemStack output, boolean creative) {
        if (creative) return List.of(input);

        input.shrink(count);
        List<ItemStack> results = new ArrayList<>();
        while (output.getCount() > output.getMaxStackSize()) {
            results.add(output.split(output.getMaxStackSize()));
        }
        results.add(output);
        if (!input.isEmpty()) results.add(input);
        return results;
    }
}
