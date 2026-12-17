package com.dmptr.playpatches;

import com.mojang.serialization.Codec;
import com.teamabnormals.blueprint.core.util.BiomeUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.Set;

enum WealdBiomeProvider implements BiomeUtil.ModdedBiomeProvider {
    INSTANCE;

    private static final Codec<WealdBiomeProvider> CODEC = Codec.unit(INSTANCE);
    private static final ResourceKey<Biome> DEEP_CAVES =
        ResourceKey.create(Registries.BIOME, ResourceLocation.parse("terralith:cave/deep_caves"));
    private static final ResourceKey<Biome> WEALD =
        ResourceKey.create(Registries.BIOME, ResourceLocation.parse("quark:glimmering_weald"));

    // Quark's erosion and continentalness ranges, with a wider depth band for Terralith.
    private static final Climate.Parameter EROSION = Climate.Parameter.span(-0.28F, 0.08F);
    private static final Climate.Parameter CONTINENTALNESS = Climate.Parameter.span(-1.2F, 0.75F);
    private static final Climate.Parameter DEPTH = Climate.Parameter.span(0.95F, 1.2F);

    static void register() {
        BiomeUtil.registerBiomeProvider(ResourceLocation.parse("playpatches:original_with_weald"), CODEC);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler,
                                       BiomeSource original, Registry<Biome> biomes) {
        Holder<Biome> biome = original.getNoiseBiome(x, y, z, sampler);
        if (y >= QuartPos.fromBlock(-16) || !biome.is(DEEP_CAVES)) {
            return biome;
        }

        Climate.TargetPoint point = sampler.sample(x, y, z);
        if (EROSION.distance(point.erosion()) == 0
                && CONTINENTALNESS.distance(point.continentalness()) == 0
                && DEPTH.distance(point.depth()) == 0) {
            return biomes.getHolderOrThrow(WEALD);
        }
        return biome;
    }

    @Override
    public Set<Holder<Biome>> getAdditionalPossibleBiomes(Registry<Biome> biomes) {
        return Set.of(biomes.getHolderOrThrow(WEALD));
    }

    @Override
    public Codec<WealdBiomeProvider> codec() {
        return CODEC;
    }
}
