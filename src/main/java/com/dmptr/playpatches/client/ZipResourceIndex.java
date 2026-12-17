package com.dmptr.playpatches.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class ZipResourceIndex {
    private static final String ASSETS = "assets/";

    private ZipFile source;
    private Map<String, List<ZipEntry>> namespaces = Map.of();

    public synchronized Enumeration<? extends ZipEntry> entries(ZipFile zip, String namespace) {
        // FilePackResources can reopen the same path after closing it.
        if (zip != source) {
            namespaces = index(zip);
            source = zip;
        }

        return Collections.enumeration(namespaces.getOrDefault(namespace, List.of()));
    }

    public synchronized void clear() {
        source = null;
        namespaces = Map.of();
    }

    private static Map<String, List<ZipEntry>> index(ZipFile zip) {
        Map<String, List<ZipEntry>> assets = new HashMap<>();
        var files = zip.entries();

        while (files.hasMoreElements()) {
            ZipEntry entry = files.nextElement();
            String path = entry.getName();
            if (entry.isDirectory() || !path.startsWith(ASSETS)) continue;

            int end = path.indexOf('/', ASSETS.length());
            if (end < 0) continue;

            String namespace = path.substring(ASSETS.length(), end);
            assets.computeIfAbsent(namespace, key -> new ArrayList<>()).add(entry);
        }

        return assets;
    }
}
