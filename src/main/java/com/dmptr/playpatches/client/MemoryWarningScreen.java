package com.dmptr.playpatches.client;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = "playpatches", value = Dist.CLIENT)
public final class MemoryWarningScreen extends Screen {
    private static final Path DISMISSED = FMLPaths.CONFIGDIR.get().resolve("playpatches-memory-warning.dismissed");
    private static boolean shown;

    private final Screen menu;
    private MultiLineLabel message;
    private int top;

    @SubscribeEvent
    public static void onOpen(ScreenEvent.Opening event) {
        if (shown || !(event.getNewScreen() instanceof TitleScreen menu)) return;
        shown = true;
        if (ClientMemory.belowWarningThreshold() && !Files.exists(DISMISSED)) {
            GraphicsStartup.deferFirstRun();
            event.setNewScreen(new MemoryWarningScreen(menu));
        }
    }

    private MemoryWarningScreen(Screen menu) {
        super(Component.translatable("playpatches.memory.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        this.menu = menu;
    }

    @Override
    protected void init() {
        var text = Component.translatable("playpatches.memory.message",
                ClientMemory.allocatedGiB(), ClientMemory.RECOMMENDED_GIB);
        message = MultiLineLabel.create(font, text, Math.min(340, width - 32));
        top = (height - 84 - message.getLineCount() * 12) / 2;
        int y = top + 40 + message.getLineCount() * 12;
        int left = width / 2 - 130;
        addRenderableWidget(Button.builder(Component.translatable("playpatches.memory.continue"), b -> onClose())
                .bounds(left, y, 260, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("playpatches.memory.dismiss"), b -> dismiss())
                .bounds(left, y + 24, 156, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("menu.quit"), b -> minecraft.stop())
                .bounds(left + 160, y + 24, 100, 20).build());
    }

    private void dismiss() {
        try {
            Files.createFile(DISMISSED);
        } catch (IOException e) {
            LogUtils.getLogger().warn("Could not save memory warning preference", e);
        }
        onClose();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(menu);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, top, 0xFFFFFF);
        message.renderCentered(graphics, width / 2, top + 24, 12, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
