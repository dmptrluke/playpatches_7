package com.dmptr.playpatches.mixin;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.automation.module.FeedingTroughModule", remap = false)
abstract class FeedingTroughModuleMixin {
    @Shadow @Final private static Set<FakePlayer> FREE_FAKE_PLAYERS;
    @Unique private static long playpatches$lastSweep = -20;

    @Redirect(method = "modifyTempt", at = @At(value = "INVOKE",
        target = "Ljava/util/WeakHashMap;entrySet()Ljava/util/Set;"))
    private static Set<Map.Entry<Animal, TroughPointerAccess>> playpatches$validateTroughs(
            WeakHashMap<Animal, TroughPointerAccess> cache, ServerLevel level, Animal animal, Ingredient food) {
        // Let Quark reclaim abandoned pointers once a second across all dimensions.
        long now = level.getGameTime();
        if (now < playpatches$lastSweep || now - playpatches$lastSweep >= 20) {
            playpatches$lastSweep = now;
            return cache.entrySet();
        }

        // valid also refreshes the food held by this animal's lure.
        var pointer = cache.get(animal);
        if (pointer != null && !pointer.playpatches$valid(animal)) {
            cache.remove(animal);
            FREE_FAKE_PLAYERS.add(pointer.playpatches$fakePlayer());
        }
        return Collections.emptySet();
    }
}
