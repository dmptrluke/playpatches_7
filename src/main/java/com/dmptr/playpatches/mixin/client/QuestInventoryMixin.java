package com.dmptr.playpatches.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.tysontheember.embersquesting.client.ui.QuestScreen", remap = false)
abstract class QuestInventoryMixin {
    @Inject(method = "show(ZZ)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/Minecraft;m_91152_(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private static void playpatches$closeInventory(CallbackInfo ci) {
        var client = Minecraft.getInstance();
        if (client.screen instanceof InventoryScreen && client.player != null) client.player.closeContainer();
    }
}
