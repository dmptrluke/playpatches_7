package com.dmptr.playpatches;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.registries.ForgeRegistries;

final class BardTrades {
    private static final ResourceLocation BARD = ResourceLocation.parse("etched:bard");

    static void adjust(VillagerTradesEvent event) {
        if (ResourceLocation.parse("friendsandfoes:beekeeper").equals(ForgeRegistries.VILLAGER_PROFESSIONS.getKey(event.getType()))) {
            event.getTrades().get(3).replaceAll(listing -> (trader, random) -> {
                var offer = listing.getOffer(trader, random);
                if (offer == null || !offer.getBaseCostA().is(Items.SHEARS) || !offer.getResult().is(Items.EMERALD)) {
                    return offer;
                }
                return new MerchantOffer(new ItemStack(Items.HONEYCOMB, 6), new ItemStack(Items.EMERALD),
                    offer.getMaxUses(), offer.getXp(), offer.getPriceMultiplier());
            });
        }

        if (!BARD.equals(ForgeRegistries.VILLAGER_PROFESSIONS.getKey(event.getType()))) {
            return;
        }

        // Match vanilla smiths so melting purchased diamond gear no longer turns a profit at base prices.
        event.getTrades().get(5).replaceAll(listing -> (trader, random) -> {
            var offer = listing.getOffer(trader, random);
            if (offer != null && offer.getBaseCostA().is(Items.DIAMOND) && offer.getResult().is(Items.EMERALD)) {
                offer.getResult().setCount(1);
            }
            return offer;
        });
    }
}
