package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.LocalKeyBindings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Mixin(value = Options.class, remap = false)
abstract class OptionsMixin {
    @Unique private LocalKeyBindings playpatches$bindings;
    @Unique private List<String> playpatches$saving;

    @ModifyExpressionValue(method = "load(Z)V", at = @At(value = "INVOKE",
        target = "Ljava/io/BufferedReader;lines()Ljava/util/stream/Stream;"))
    private Stream<String> playpatches$loadBindings(Stream<String> lines, @Local(argsOnly = true) boolean limited) {
        if (playpatches$bindings == null) {
            playpatches$bindings = new LocalKeyBindings(((Options) (Object) this).getFile());
        }
        return playpatches$bindings.load(lines, limited);
    }

    @WrapOperation(method = "m_92169_", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/Options;m_168427_(Lnet/minecraft/client/Options$FieldAccess;)V"))
    private void playpatches$saveBindings(Options options, Options.FieldAccess fields, Operation<Void> process,
                                         @Local PrintWriter writer) {
        playpatches$saving = new ArrayList<>();
        try {
            process.call(options, fields);
            if (playpatches$bindings != null) playpatches$bindings.save(writer, playpatches$saving);
        } finally {
            playpatches$saving = null;
        }
    }

    // Forge has already encoded the key and its modifier here.
    @WrapOperation(method = "processOptionsForge", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/Options$FieldAccess;m_141943_(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
    private String playpatches$routeBinding(Options.FieldAccess fields, String name, String value, Operation<String> process) {
        if (playpatches$saving == null || !name.startsWith("key_")) return process.call(fields, name, value);
        playpatches$saving.add(name + ":" + value);
        return value;
    }
}
