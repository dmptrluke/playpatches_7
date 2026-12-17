package com.dmptr.playpatches.client;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraftforge.fml.ModList;

// Keep Iris types out of mixin bytecode so Mixin can transform Mantle without Oculus.
public final class OculusCompat {
    private static final boolean LOADED = ModList.get().isLoaded("oculus");

    private OculusCompat() {}

    public static boolean isShaderPackActive() {
        return LOADED && IrisApi.getInstance().isShaderPackInUse();
    }
}
