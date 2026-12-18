package com.dmptr.playpatches.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.wdiscute.sellingbin.bin.Currency", remap = false)
abstract class SellingBinCurrencyMixin {
    @Unique
    private static final TagKey<Item> PLAYPATCHES_FISH = TagKey.create(Registries.ITEM, ResourceLocation.parse("starcatcher:fishable"));

    // Both manual and automated insertion require a positive price. Exclude pearls and farmed fish here.
    @Inject(method = "calculateValueFromSingleStack(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/player/Player;)I",
        at = @At("HEAD"), cancellable = true)
    private static void playpatches$requireCatch(ItemStack stack, BlockEntity bin, Player player,
                                                 CallbackInfoReturnable<Integer> cir) {
        var tag = stack.getTag();
        if (tag == null || !tag.contains("starcatcher:caught_fish_info", Tag.TAG_COMPOUND) || !stack.is(PLAYPATCHES_FISH)) {
            cir.setReturnValue(0);
        }
    }
}
