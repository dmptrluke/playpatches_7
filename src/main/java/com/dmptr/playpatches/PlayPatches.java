package com.dmptr.playpatches;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod("playpatches")
public final class PlayPatches {
    public PlayPatches() {
        if (ModList.get().isLoaded("blueprint")) {
            WealdBiomeProvider.register();
        }
        MinecraftForge.EVENT_BUS.addListener(MonsterSpawns::filter);
    }
}
