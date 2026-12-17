package com.dmptr.playpatches;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.fml.ModList;
import org.violetmoon.quark.content.mobs.module.StonelingsModule;
import org.violetmoon.quark.content.mobs.module.ToretoiseModule;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.world.TinkerWorld;

final class MonsterSpawns {
    private static final boolean QUARK = ModList.get().isLoaded("quark");
    private static final boolean TINKERS = ModList.get().isLoaded("tconstruct");

    static void filter(LevelEvent.PotentialSpawns event) {
        if (event.getMobCategory() != MobCategory.MONSTER) {
            return;
        }

        // Forge exposes a live, read-only view. Remove through the event in reverse order.
        var entries = event.getSpawnerDataList();
        for (int i = entries.size() - 1; i >= 0; i--) {
            var entry = entries.get(i);
            if (ineligible(entry.type, event)) {
                event.removeSpawnerData(entry);
            }
        }
    }

    private static boolean ineligible(EntityType<?> type, LevelEvent.PotentialSpawns event) {
        var pos = event.getPos();
        if (QUARK) {
            if (type == StonelingsModule.stonelingType) {
                return pos.getY() > StonelingsModule.maxYLevel;
            }
            if (type == ToretoiseModule.toretoiseType) {
                return pos.getY() > ToretoiseModule.maxYLevel;
            }
        }

        if (TINKERS) {
            if (type == TinkerWorld.skySlimeEntity.get()) {
                return !event.getLevel().getBlockState(pos.below()).is(TinkerTags.Blocks.SKY_SLIME_SPAWN);
            }
            if (type == TinkerWorld.enderSlimeEntity.get()) {
                return !event.getLevel().getBlockState(pos.below()).is(TinkerTags.Blocks.ENDER_SLIME_SPAWN);
            }
        }
        return false;
    }
}
