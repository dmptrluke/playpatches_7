package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.ZipResourceIndex;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@Mixin(value = FilePackResources.class, remap = false)
abstract class FilePackResourcesMixin {
    @Unique
    private final ZipResourceIndex playpatches$assets = new ZipResourceIndex();

    // Keep Minecraft's path checks and the Fusion and FancyMenu hooks intact.
    @Redirect(method = {"listResources", "m_8031_"}, at = @At(
        value = "INVOKE", target = "Ljava/util/zip/ZipFile;entries()Ljava/util/Enumeration;"
    ))
    private Enumeration<? extends ZipEntry> playpatches$namespaceEntries(
        ZipFile zip, PackType type, String namespace, String path, PackResources.ResourceOutput output
    ) {
        if (type != PackType.CLIENT_RESOURCES) return zip.entries();
        return playpatches$assets.entries(zip, namespace);
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void playpatches$clearIndex(CallbackInfo ci) {
        playpatches$assets.clear();
    }
}
