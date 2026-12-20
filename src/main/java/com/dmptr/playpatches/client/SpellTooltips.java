package com.dmptr.playpatches.client;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "playpatches", value = Dist.CLIENT)
public final class SpellTooltips {
    private SpellTooltips() {}

    @SubscribeEvent
    public static void addHints(ItemTooltipEvent event) {
        var item = event.getItemStack();
        if (item.is(ItemRegistry.DIAMOND_SPELL_BOOK.get())) {
            event.getToolTip().add(Component.translatable("playpatches.spellbook.conversion").withStyle(ChatFormatting.GRAY));
        } else if (item.is(ItemRegistry.SCROLL.get()) && event.getEntity() != null && ISpellContainer.isSpellContainer(item)) {
            var spells = ISpellContainer.get(item);
            if (spells != null && spells.getActiveSpells().stream()
                    .anyMatch(slot -> slot.getSpell().getRecastCount(slot.getLevel(), event.getEntity()) > 0)) {
                event.getToolTip().add(Component.translatable("playpatches.scroll.inscribe").withStyle(ChatFormatting.YELLOW));
            }
        }
    }
}
