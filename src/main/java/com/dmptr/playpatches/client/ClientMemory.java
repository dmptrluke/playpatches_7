package com.dmptr.playpatches.client;

import java.math.RoundingMode;
import java.text.NumberFormat;

public final class ClientMemory {
    public static final int RECOMMENDED_GIB = 8;

    private ClientMemory() {}

    public static String allocatedGiB() {
        var format = NumberFormat.getNumberInstance();
        format.setMaximumFractionDigits(2);
        // Never round a below-threshold allocation up to the recommended amount.
        format.setRoundingMode(RoundingMode.DOWN);
        return format.format(Runtime.getRuntime().maxMemory() / (double) (1L << 30));
    }

    public static boolean belowWarningThreshold() {
        return Runtime.getRuntime().maxMemory() < (6L << 30);
    }

    public static boolean belowRecommendation() {
        return Runtime.getRuntime().maxMemory() < ((long) RECOMMENDED_GIB << 30);
    }
}
