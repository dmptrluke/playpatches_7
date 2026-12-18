package com.dmptr.playpatches;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

@Mod("playpatches")
public final class PlayPatches {
    public PlayPatches() {
        MinecraftForge.EVENT_BUS.addListener(MonsterSpawns::filter);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, BardTrades::adjust);
    }
}
