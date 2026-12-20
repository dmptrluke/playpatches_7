package com.dmptr.playpatches.client;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.config.CheatMode;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.screen.EmiScreenBase;
import dev.emi.emi.screen.EmiScreenManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.lang.ref.WeakReference;
import java.util.List;

public final class EmiAdminControls {
    private static final ItemStack CHEATS = new ItemStack(Items.COMMAND_BLOCK);
    private static final ItemStack CREATIVE = new ItemStack(Items.GRASS_BLOCK);
    private static final ItemStack SURVIVAL = new ItemStack(Items.IRON_SWORD);
    private static final ItemStack CLEAR = new ItemStack(Items.SUNFLOWER);
    private static final ItemStack RAIN = new ItemStack(Items.WATER_BUCKET);

    // An operator's temporary choice must not change EMI's saved default on other servers.
    private static WeakReference<ClientPacketListener> connection = new WeakReference<>(null);
    private static CheatMode configuredMode;
    private static Boolean cheatOverride;

    private EmiAdminControls() {}

    public static Boolean cheatOverride() {
        if (cheatOverride == null) return null;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !connection.refersTo(player.connection) || !player.hasPermissions(2)
                || configuredMode != EmiConfig.cheatMode) {
            cheatOverride = null;
        }
        return cheatOverride;
    }

    private record Row(int x, int y, int size) {
        int left(int index) {
            return x + index * (size + 2);
        }

        int hovered(double mouseX, double mouseY) {
            if (mouseY >= y && mouseY < y + size) {
                for (int i = 0; i < 3; i++) {
                    if (mouseX >= left(i) && mouseX < left(i) + size) return i;
                }
            }
            return -1;
        }
    }

    private static Row layout(EmiScreenBase screen) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.hasPermissions(2) || screen.isEmpty() || EmiScreenManager.isDisabled()) {
            return null;
        }

        var settings = EmiScreenManager.emi;
        var tree = EmiScreenManager.tree;
        var search = EmiScreenManager.search;
        int x = tree.visible ? tree.getX() + tree.getWidth() + 2
                : settings.visible ? settings.getX() + settings.getWidth() + 2 : 2;
        int y = settings.getY();
        int end = screen.screen().width;
        if (search.isVisible() && search.getY() + search.getHeight() > y) end = search.getX() - 1;
        if (screen.bounds().bottom() > y) end = Math.min(end, screen.bounds().left());

        // Keep all three controls on EMI's bottom row even at large GUI scales.
        int size = Math.min(20, (end - x) / 3 - 2);
        return size < 9 ? null : new Row(x, y + (20 - size) / 2, size);
    }

    public static void render(EmiScreenBase screen, GuiGraphics graphics, int mouseX, int mouseY) {
        Row row = layout(screen);
        if (row == null) return;

        Minecraft client = Minecraft.getInstance();
        boolean cheating = EmiApi.isCheatMode();
        boolean creative = client.player.isCreative();
        boolean raining = client.level.isRaining();
        int hovered = row.hovered(mouseX, mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 100);
        draw(graphics, row, 0, CHEATS, hovered == 0);
        draw(graphics, row, 1, creative ? SURVIVAL : CREATIVE, hovered == 1);
        draw(graphics, row, 2, raining ? CLEAR : RAIN, hovered == 2);
        if (cheating) graphics.renderOutline(row.x, row.y, row.size, row.size, 0xff71ff65);
        switch (hovered) {
            case 0 -> graphics.renderTooltip(client.font, Component.translatable(
                    cheating ? "playpatches.cheats.on" : "playpatches.cheats.off"), mouseX, mouseY);
            case 1 -> graphics.renderTooltip(client.font, Component.translatable(
                    creative ? "playpatches.survival" : "playpatches.creative"), mouseX, mouseY);
            case 2 -> graphics.renderComponentTooltip(client.font, List.of(
                    Component.translatable(raining ? "playpatches.clear" : "playpatches.rain"),
                    Component.translatable("playpatches.thunder")), mouseX, mouseY);
        }
        graphics.pose().popPose();
    }

    private static void draw(GuiGraphics graphics, Row row, int index, ItemStack icon, boolean hovered) {
        graphics.pose().pushPose();
        graphics.pose().translate(row.left(index), row.y, 0);
        float scale = row.size / 20f;
        graphics.pose().scale(scale, scale, 1);
        graphics.blitNineSliced(AbstractWidget.WIDGETS_LOCATION, 0, 0, 20, 20, 5, 200, 20, 0, hovered ? 86 : 66);
        graphics.renderItem(icon, 2, 2);
        graphics.pose().popPose();
    }

    public static boolean click(double mouseX, double mouseY, int button) {
        Row row = layout(EmiScreenBase.getCurrent());
        if (row == null) return false;
        int index = row.hovered(mouseX, mouseY);
        if (index < 0 || (button != 0 && !(index == 2 && button == 1))) return false;

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        switch (index) {
            case 0 -> {
                boolean enabled = EmiApi.isCheatMode();
                connection = new WeakReference<>(player.connection);
                configuredMode = EmiConfig.cheatMode;
                cheatOverride = !enabled;
            }
            case 1 -> player.connection.sendCommand(player.isCreative() ? "gamemode survival" : "gamemode creative");
            case 2 -> player.connection.sendCommand(button == 1 ? "weather thunder"
                    : client.level.isRaining() ? "weather clear" : "weather rain");
        }
        EmiScreenManager.emi.playDownSound(client.getSoundManager());
        return true;
    }
}
