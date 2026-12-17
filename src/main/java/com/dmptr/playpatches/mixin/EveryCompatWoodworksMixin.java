package com.dmptr.playpatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.every_compat.misc.HardcodedBlockType", remap = false)
abstract class EveryCompatWoodworksMixin {
    // Quark registers these blocks but disables them when Woodworks is present.
    // Only override the default registry lookup, leaving explicit exclusions intact.
    @Inject(method = "isWoodBlockAlreadyRegistered", at = @At("RETURN"), cancellable = true)
    private static void playpatches$allowQuarkWoods(String entry, String name, @Coerce Object wood,
                                                    String module, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() != null || !module.equals("woodworks")) return;

        String id = wood.toString();
        if (!id.startsWith("quark:")) return;

        String type = id.substring("quark:".length());
        if (name.equals(type + "_bookshelf") || name.equals(type + "_ladder") || name.equals(type + "_chest")) {
            cir.setReturnValue(false);
        }
    }
}
