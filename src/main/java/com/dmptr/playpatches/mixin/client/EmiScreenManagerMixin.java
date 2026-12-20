package com.dmptr.playpatches.mixin.client;

import com.dmptr.playpatches.client.EmiAdminControls;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.emi.emi.screen.EmiScreenManager", remap = false)
abstract class EmiScreenManagerMixin {
    @Inject(method = "renderWidgets", at = @At("RETURN"))
    private static void playpatches$drawControls(EmiDrawContext context, int x, int y, float delta,
                                                  EmiScreenBase screen, CallbackInfo ci) {
        EmiAdminControls.render(screen, context.raw(), x, y);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private static void playpatches$clickControls(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (EmiAdminControls.click(x, y, button)) cir.setReturnValue(true);
    }
}
