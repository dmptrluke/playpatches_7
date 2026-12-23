package com.dmptr.playpatches.client;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class LocalKeyBindings {
    // Sample before the first local save, even when a launcher has already created options.txt.
    static final boolean EXISTED_AT_STARTUP = Files.exists(FMLPaths.GAMEDIR.get().resolve("keybindings.txt"));

    private final List<String> synced = new ArrayList<>();
    private final Path path;
    private boolean writable;

    public LocalKeyBindings(File options) {
        path = fileFor(options).toPath();
    }

    public static File fileFor(File options) {
        return new File(options.getParentFile(), "keybindings.txt");
    }

    // Preserve launcher settings in options.txt, but only pass local bindings to Forge.
    public Stream<String> load(Stream<String> options, boolean forgeLoad) {
        synced.clear();
        List<String> settings = new ArrayList<>();
        options.forEach(line -> {
            if (line.startsWith("key_")) synced.add(line);
            else settings.add(line);
        });

        try {
            if (Files.exists(path)) {
                for (String line : Files.readAllLines(path)) {
                    if (line.startsWith("key_")) settings.add(line);
                }
            }
            // The first pass runs before Forge registers modded keys.
            writable = forgeLoad;
        } catch (IOException e) {
            writable = false;
            LogUtils.getLogger().error("Unable to read {}", path, e);
        }
        return settings.stream();
    }

    public void save(PrintWriter options, List<String> bindings) {
        synced.forEach(options::println);
        if (!writable || bindings.isEmpty()) return;

        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            Files.write(temp, bindings);
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LogUtils.getLogger().error("Unable to save {}", path, e);
        }
    }
}
