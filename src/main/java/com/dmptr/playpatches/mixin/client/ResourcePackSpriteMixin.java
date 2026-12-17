package com.dmptr.playpatches.mixin.client;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpriteLoader.class, remap = false)
abstract class ResourcePackSpriteMixin {
    @Inject(method = {"loadSprite", "m_245083_"}, at = @At("HEAD"), cancellable = true)
    private static void playpatches$skipUnusedSprites(ResourceLocation id, Resource resource,
                                                     CallbackInfoReturnable<SpriteContents> cir) {
        // Other packs can use their own namespaces for shared textures.
        String pack = resource.sourcePackId();
        boolean rfTools = pack.startsWith("RFTools-Reworked-");
        boolean supported = rfTools
            || pack.startsWith("Modded Omelet")
            || pack.startsWith("ModdedGalleryCompat")
            || pack.startsWith("Standardized Ingots")
            || pack.startsWith("Banner Pattern Clarity");
        if (!supported) return;

        String path = id.getPath();
        boolean usesModIds = path.startsWith("item/") || (rfTools && path.startsWith("block/"));

        if (usesModIds && !ModList.get().isLoaded(id.getNamespace())) {
            // SpriteLoader discards null results before stitching the atlas.
            cir.setReturnValue(null);
        }
    }
}
