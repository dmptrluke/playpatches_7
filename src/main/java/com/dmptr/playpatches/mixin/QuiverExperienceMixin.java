package com.dmptr.playpatches.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(targets = "it.hurts.sskirillss.relics.items.relics.back.ArrowQuiverItem$Events", remap = false)
abstract class QuiverExperienceMixin {
    @WrapWithCondition(method = "onLivingHurt", at = @At(value = "INVOKE",
        target = "Lit/hurts/sskirillss/relics/items/relics/base/IRelicItem;spreadExperience(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;I)V"))
    private static boolean playpatches$ignorePractice(@Coerce Object relic, LivingEntity wearer, ItemStack stack,
            int experience, @Local(argsOnly = true) LivingHurtEvent event) {
        return !"dummmmmmy:target_dummy".equals(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType())));
    }
}
