package com.dmptr.playpatches;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("playpatches")
public final class PlayPatches {
    public PlayPatches(FMLJavaModLoadingContext context) {
        context.getModEventBus().addListener(ReduceLoot::register);
        MinecraftForge.EVENT_BUS.addListener(MonsterSpawns::filter);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, BardTrades::adjust);
    }
}
