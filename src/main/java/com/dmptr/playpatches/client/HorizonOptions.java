package com.dmptr.playpatches.client;

import com.seibel.distanthorizons.api.enums.config.quickOptions.EDhApiQualityPreset;
import com.seibel.distanthorizons.api.enums.config.quickOptions.EDhApiThreadPreset;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiRendererMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiAfterDhInitEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiWorldLoadEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiEventParam;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.world.DhApiWorldProxy;
import com.seibel.distanthorizons.core.config.eventHandlers.presets.RenderQualityPresetConfigEventHandler;
import com.seibel.distanthorizons.core.config.eventHandlers.presets.ThreadPresetConfigEventHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import toni.sodiumoptionsapi.api.options.ModOptionsBuilder;
import toni.sodiumoptionsapi.api.options.OptionImpact;
import toni.sodiumoptionsapi.api.options.SodiumOptions;

@Mod.EventBusSubscriber(modid = "playpatches", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HorizonOptions {
    private HorizonOptions() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("distanthorizons") && ModList.get().isLoaded("sodium_options_api")) {
            BackgroundUpdates.register();
            SodiumOptions.register("distanthorizons", HorizonOptions::build);
        }
    }

    // Disabling the renderer and distant generator still leaves nearby chunk conversion and server sync running.
    private static final class BackgroundUpdates {
        private static boolean paused;

        static void register() {
            DhApiEventRegister.on(DhApiAfterDhInitEvent.class, new DhApiAfterDhInitEvent() {
                @Override
                public void afterDistantHorizonsInit(DhApiEventParam<Void> event) {
                    Config.Client.Advanced.Debugging.rendererMode.addValueChangeListener(value -> refresh());
                    Config.Common.WorldGenerator.generatorPlan.addValueChangeListener(value -> refresh());
                    refresh();
                }
            });
            DhApiEventRegister.on(DhApiWorldLoadEvent.class, new DhApiWorldLoadEvent() {
                @Override
                public void onWorldLoad(DhApiEventParam<EventParam> event) {
                    // DH resets the read-only flag on disconnect.
                    if (paused) DhApiWorldProxy.INSTANCE.setReadOnly(true);
                }
            });
        }

        private static void refresh() {
            boolean off = Config.Client.Advanced.Debugging.rendererMode.getTrueValue() == EDhApiRendererMode.DISABLED
                    && Config.Common.WorldGenerator.generatorPlan.getTrueValue() == EDhApiGeneratorPlan.DISABLED;
            if (off == paused) return;

            paused = off;
            DhApiWorldProxy.INSTANCE.setReadOnly(paused, false);
            updateSync(Config.Server.synchronizeOnLoad);
            updateSync(Config.Server.enableRealTimeUpdates);
        }

        private static void updateSync(ConfigEntry<Boolean> option) {
            if (paused && option.getApiValue() == null) {
                option.setApiValue(false, "PlayPatches");
            } else if (!paused && "PlayPatches".equals(option.getApiUser())) {
                option.setApiValue(null, "PlayPatches");
            }
        }
    }

    private static Component valueLabel(Enum<?> value) {
        return Component.translatable("distanthorizons.config.enum." + value.getDeclaringClass().getSimpleName()
                + "." + value.name());
    }

    public static void disableDistantTerrain() {
        Config.Client.Advanced.Debugging.rendererMode.set(EDhApiRendererMode.DISABLED);
        Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.DISABLED);
        Config.Common.WorldGenerator.chunkGeneratorMode.set(EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath("playpatches", name);
    }

    private static Component label(String key) {
        return Component.translatable("playpatches.horizons." + key);
    }

    private static void build(ModOptionsBuilder mod) {
        var renderer = Config.Client.Advanced.Debugging.rendererMode;
        var distance = Config.Client.Advanced.Graphics.Quality.lodChunkRenderDistanceRadius;
        var generation = Config.Common.WorldGenerator.generatorPlan;
        var chunks = Config.Common.WorldGenerator.chunkGeneratorMode;

        // Bind the saved settings so DH's own menu stays editable after switching profiles.
        var terrain = mod.createOptionGroup(id("terrain"));
        terrain.addOption(mod.createBooleanOption(id("rendering"))
                .setName(label("rendering")).setTooltip(label("rendering.tooltip"))
                .setImpact(OptionImpact.HIGH)
                .setBinding(on -> renderer.uiSet(on ? EDhApiRendererMode.DEFAULT : EDhApiRendererMode.DISABLED),
                        () -> renderer.getTrueValue() != EDhApiRendererMode.DISABLED));
        terrain.addOption(mod.createIntegerOption(id("distance"))
                .setName(label("distance")).setTooltip(label("distance.tooltip"))
                .setRange(distance.getMin(), distance.getMax(), 1)
                .setImpact(OptionImpact.HIGH)
                .setBinding(distance::uiSet, distance::getTrueValue));

        // DH batches preset changes until its options screen closes. Flush them on Apply here too.
        terrain.addOption(mod.createEnumOption(id("quality"), EDhApiQualityPreset.class)
                .setElementNameProvider(HorizonOptions::valueLabel)
                .setName(label("quality")).setTooltip(label("quality.tooltip"))
                .setImpact(OptionImpact.HIGH)
                .setBinding(Config.Client.qualityPresetSetting::uiSet, Config.Client.qualityPresetSetting::getTrueValue)
                .setStorageHandler(RenderQualityPresetConfigEventHandler.INSTANCE::onConfigUiClosed));
        terrain.addOption(mod.createEnumOption(id("cpu"), EDhApiThreadPreset.class)
                .setElementNameProvider(HorizonOptions::valueLabel)
                .setName(label("cpu")).setTooltip(label("cpu.tooltip"))
                .setImpact(OptionImpact.HIGH)
                .setBinding(Config.Client.threadPresetSetting::uiSet, Config.Client.threadPresetSetting::getTrueValue)
                .setStorageHandler(ThreadPresetConfigEventHandler.INSTANCE::onConfigUiClosed));
        terrain.addOption(mod.createEnumOption(id("generation"), EDhApiGeneratorPlan.class)
                .setElementNameProvider(HorizonOptions::valueLabel)
                .setName(label("generation")).setTooltip(label("generation.tooltip"))
                .setImpact(OptionImpact.HIGH)
                .setBinding(generation::uiSet, generation::getTrueValue));
        terrain.addOption(mod.createEnumOption(id("chunks"), EDhApiDistantGeneratorMode.class)
                .setElementNameProvider(HorizonOptions::valueLabel)
                .setName(label("chunks")).setTooltip(label("chunks.tooltip"))
                .setImpact(OptionImpact.HIGH)
                .setBinding(chunks::uiSet, chunks::getTrueValue));
        mod.setName("Distant Horizons").addPage(mod.createOptionPage(id("horizons"))
                .setName(label("terrain")).addOptionGroup(terrain));
    }
}
