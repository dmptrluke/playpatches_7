package com.dmptr.playpatches.mixin.client;

import com.possible_triangle.flightlib.logic.network.KeyEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;

@Pseudo
@Mixin(targets = "com.possible_triangle.flightlib.logic.ControlSender", remap = false)
abstract class ControlSenderMixin {
    @Unique
    private WeakReference<LocalPlayer> playpatches$syncedPlayer = new WeakReference<>(null);

    @Inject(method = "sync", at = @At("HEAD"), cancellable = true)
    private void playpatches$skipUnchangedInput(KeyEvent event, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || event.getKey().getToggle()) return;

        if (playpatches$syncedPlayer.refersTo(player) && event.getKey().isPressed(player) == event.getPressed()) {
            ci.cancel();
        }
    }

    // Flight Lib stores keys by UUID, but the server resets movement on logout and dimension changes.
    @Inject(method = "onTick", at = @At("RETURN"))
    private void playpatches$rememberPlayer(LocalPlayer player, CallbackInfo ci) {
        if (!playpatches$syncedPlayer.refersTo(player)) {
            playpatches$syncedPlayer = new WeakReference<>(player);
        }
    }
}
