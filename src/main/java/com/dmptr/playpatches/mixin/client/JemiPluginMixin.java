package com.dmptr.playpatches.mixin.client;

import dev.emi.emi.api.EmiStackProvider;
import dev.emi.emi.api.stack.EmiStackInteraction;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.library.plugins.vanilla.ingredients.subtypes.PotionSubtypeInterpreter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.JemiPlugin", remap = false)
abstract class JemiPluginMixin {
    @Shadow public static IJeiRuntime runtime;

    // EMI skips JEI's vanilla subtype registration. Create enumerates JEI's potions for its spout and drain.
    @Inject(method = "registerItemSubtypes", at = @At("RETURN"))
    private void playpatches$registerPotionTypes(ISubtypeRegistration registration, CallbackInfo ci) {
        var interpreter = PotionSubtypeInterpreter.INSTANCE;
        registration.registerSubtypeInterpreter(Items.POTION, interpreter);
        registration.registerSubtypeInterpreter(Items.SPLASH_POTION, interpreter);
        registration.registerSubtypeInterpreter(Items.LINGERING_POTION, interpreter);
        registration.registerSubtypeInterpreter(Items.TIPPED_ARROW, interpreter);
    }

    // A final inventory frame can render after JEI releases its runtime.
    @ModifyArg(method = "register", at = @At(
        value = "INVOKE",
        target = "Ldev/emi/emi/api/EmiRegistry;addGenericStackProvider(Ldev/emi/emi/api/EmiStackProvider;)V"
    ))
    private EmiStackProvider<Screen> playpatches$guardTooltip(EmiStackProvider<Screen> provider) {
        return (screen, x, y) -> runtime == null ? EmiStackInteraction.EMPTY : provider.getStackAt(screen, x, y);
    }
}
