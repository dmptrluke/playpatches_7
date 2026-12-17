package com.dmptr.playpatches.mixin;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "tech.thatgravyboat.creeperoverhaul.common.registry.ModSpawns", remap = false)
abstract class CaveCreeperSpawnsMixin {
    @Unique
    private static final Map<ResourceLocation, ResourceKey<Biome>> playpatches$caves = Map.of(
        ResourceLocation.parse("creeperoverhaul:desert_creeper"),
        ResourceKey.create(Registries.BIOME, ResourceLocation.parse("yungscavebiomes:lost_caves")),
        ResourceLocation.parse("creeperoverhaul:snowy_creeper"),
        ResourceKey.create(Registries.BIOME, ResourceLocation.parse("yungscavebiomes:frosted_caves"))
    );

    // Both surface rules require elevation above sea level. Snowy Creepers also check surface blocks.
    @Inject(method = {"checkMonsterSpawnRulesAbove", "checkDayMonsterSpawnRulesAbove"},
        at = @At("HEAD"), cancellable = true, require = 2)
    private static void playpatches$checkCaveSpawn(EntityType<? extends Monster> type, ServerLevelAccessor level,
                                                  MobSpawnType reason, BlockPos pos, RandomSource random,
                                                  CallbackInfoReturnable<Boolean> cir) {
        var cave = playpatches$caves.get(EntityType.getKey(type));
        if (cave != null && level.getBiome(pos).is(cave)) {
            cir.setReturnValue(Monster.checkMonsterSpawnRules(type, level, reason, pos, random));
        }
    }
}
