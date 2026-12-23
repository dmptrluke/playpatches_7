package com.dmptr.playpatches.client;

public final class ClientMemory {
    public static final int RECOMMENDED_GIB = 8;

    private ClientMemory() {}

    public static boolean belowRecommendation() {
        return Runtime.getRuntime().maxMemory() < ((long) RECOMMENDED_GIB << 30);
    }
}
