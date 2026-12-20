package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.LocalKeyBindings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.io.File;

@Pseudo
@Mixin(targets = "net.blay09.mods.defaultoptions.DefaultOptionsInitializer", remap = false)
abstract class DefaultOptionsInitializerMixin {
    // Only local choices should prevent Default Options from applying a pack binding.
    @ModifyArg(method = "collectSeenKeys", index = 0, at = @At(value = "INVOKE",
        target = "Lcom/google/common/io/Files;newReader(Ljava/io/File;Ljava/nio/charset/Charset;)Ljava/io/BufferedReader;"))
    private static File playpatches$localBindings(File options) {
        return LocalKeyBindings.fileFor(options);
    }
}
