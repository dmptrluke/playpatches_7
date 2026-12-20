package com.dmptr.playpatches.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.MantleEvents;

@Mixin(value = Player.class, remap = false)
abstract class PlayerDeathMixin {
    @Unique
    private static final TagKey<Item> PLAYPACK_KEEP_ON_DEATH =
        ItemTags.create(ResourceLocation.fromNamespaceAndPath("playpack", "keep_on_death"));

    // After Curse of Vanishing, let Mantle return these stacks before Corpse collects the drops.
    @Inject(method = {"destroyVanishingCursedItems", "m_36345_"}, at = @At("RETURN"))
    private void playpatches$keepEquipment(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player) || player instanceof FakePlayer
                || !ModList.get().isLoaded("mantle")) {
            return;
        }

        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < 2; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(PLAYPACK_KEEP_ON_DEATH)) {
                stack.getOrCreateTag().putInt(MantleEvents.SOULBOUND_SLOT, slot);
            }
        }

        for (int slot = Inventory.INVENTORY_SIZE; slot < Inventory.SLOT_OFFHAND; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                stack.getOrCreateTag().putInt(MantleEvents.SOULBOUND_SLOT, slot);
            }
        }
    }
}
