package com.dmptr.earlyloader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraftforge.forgespi.locating.IDependencyLocator;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.forgespi.locating.ModFileFactory;

public final class CaveDependencyLocator implements IDependencyLocator {
    private static final String CAVE_SHA256 =
        "b799668cbbc0903e885f5b638119d0221186e5dbfe812eaf391f86ab8a97bd42";

    @Override
    public String name() {
        return "PlayPatches Early Loader";
    }

    @Override
    public List<IModFile> scanMods(Iterable<IModFile> files) {
        IModFile caves = null;
        boolean playPatches = false;
        for (IModFile file : files) {
            if (file.getModFileInfo() == null) continue;
            for (var mod : file.getModInfos()) {
                switch (mod.getModId()) {
                    case "terrablender" -> { return List.of(); }
                    case "playpatches" -> playPatches = true;
                    case "yungscavebiomes" -> caves = file;
                }
            }
        }
        if (playPatches && caves != null) {
            allowDirectPlacement(caves);
        }
        return List.of();
    }

    private static void allowDirectPlacement(IModFile file) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file.getFilePath()));
            if (!HexFormat.of().formatHex(digest).equals(CAVE_SHA256)) {
                throw new IllegalStateException("Expected YUNG's Cave Biomes 2.0.5 for Forge 1.20.1");
            }

            var dependency = file.getModInfos().get(0).getDependencies().stream()
                .filter(dep -> dep.getModId().equals("terrablender"))
                .findFirst().orElseThrow();

            // Forge 47.4.28 parses the file again before sorting. Reuse this file's
            // metadata so only its TerraBlender requirement becomes optional.
            var metadata = file.getModFileInfo();
            var parser = file.getClass().getDeclaredField("parser");
            parser.setAccessible(true);
            var mandatory = dependency.getClass().getDeclaredField("mandatory");
            mandatory.setAccessible(true);
            parser.set(file, (ModFileFactory.ModFileInfoParser) source -> metadata);
            mandatory.setBoolean(dependency, false);
        } catch (IOException | NoSuchAlgorithmException | ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot enable direct cave placement on this Forge version", e);
        }
    }

    @Override public void initArguments(Map<String, ?> arguments) {}
    @Override public void scanFile(IModFile file, Consumer<Path> consumer) {}
    @Override public boolean isValid(IModFile file) { return false; }
}
