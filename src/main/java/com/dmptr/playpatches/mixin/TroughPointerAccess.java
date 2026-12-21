package com.dmptr.playpatches.mixin;

import net.minecraft.world.entity.animal.Animal;
import net.minecraftforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.automation.module.FeedingTroughModule$TroughPointer", remap = false)
public interface TroughPointerAccess {
    @Invoker("valid") boolean playpatches$valid(Animal animal);
    @Accessor("fakePlayer") FakePlayer playpatches$fakePlayer();
}
