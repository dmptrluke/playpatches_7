package com.dmptr.playpatches.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NaturalSpawner.class, remap = false)
abstract class FriendsAndFoesSpawnsMixin {
    @Inject(method = {"spawnCategoryForChunk", "m_47045_"}, at = @At("HEAD"), cancellable = true)
    private static void playpatches$filterSpawnSearches(MobCategory category, ServerLevel level, LevelChunk chunk,
            NaturalSpawner.SpawnPredicate predicate, NaturalSpawner.AfterSpawnCallback afterSpawn, CallbackInfo ci) {
        // PlayPack disables Glares, but Friends & Foes still registers their category.
        if (category.name().equals("FRIENDSANDFOES_GLARES")) {
            ci.cancel();
        } else if (category.name().equals("FRIENDSANDFOES_RASCALS") && !playpatches$hasMineshaft(level, chunk)) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean playpatches$hasMineshaft(ServerLevel level, LevelChunk chunk) {
        // References include structures starting in adjacent chunks. Keep the exact piece check in Friends & Foes.
        var references = chunk.getAllReferences();
        if (references.isEmpty()) return false;

        var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (var structure : references.keySet()) {
            if (structures.wrapAsHolder(structure).is(StructureTags.MINESHAFT)) return true;
        }
        return false;
    }
}
