package com.dmptr.playpatches;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.registries.ForgeRegistries;

final class BardTrades {
    private static final ResourceLocation BARD = ResourceLocation.parse("etched:bard");

    static void adjust(VillagerTradesEvent event) {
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
