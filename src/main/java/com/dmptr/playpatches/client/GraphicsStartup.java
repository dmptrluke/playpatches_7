package com.dmptr.playpatches.client;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GraphicsStartup {
    private static final Path PENDING = FMLPaths.CONFIGDIR.get().resolve("playpatches-preset.pending");

    private GraphicsStartup() {}

    // Quitting at the warning can save keybindings before a preset has been selected.
    public static void deferFirstRun() {
        if (LocalKeyBindings.EXISTED_AT_STARTUP || Files.exists(PENDING)) return;
        try {
            Files.createFile(PENDING);
        } catch (IOException e) {
            LogUtils.getLogger().warn("Could not save pending graphics setup", e);
        }
    }

    public static boolean takeFirstRun() {
        try {
            if (Files.deleteIfExists(PENDING)) return true;
        } catch (IOException e) {
            LogUtils.getLogger().warn("Could not clear pending graphics setup", e);
        }
        return !LocalKeyBindings.EXISTED_AT_STARTUP;
    }
}
