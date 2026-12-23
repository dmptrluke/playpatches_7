package com.dmptr.playpatches.client;

import java.util.Map;
import java.util.Objects;

import static java.util.Map.entry;

public final class ShaderProfiles {
    // Oculus omits values equal to Supplemental Patches' defaults when saving the shader settings.
    private static final Map<String, String> DEFAULTS = Map.ofEntries(
            entry("SHADOW_QUALITY", "2"), entry("shadowDistance", "192.0"),
            entry("WATER_REFLECT_QUALITY", "2"), entry("BLOCK_REFLECT_QUALITY", "3"),
            entry("LIGHTSHAFT_QUALI_DEFINE", "2"), entry("SSAO_QUALI_DEFINE", "2"),
            entry("FXAA_DEFINE", "1"), entry("DETAIL_QUALITY", "2"),
            entry("CLOUD_QUALITY", "2"), entry("ANISOTROPIC_FILTER", "0"),
            entry("COLORED_LIGHTING", "0"), entry("WORLD_SPACE_REFLECTIONS", "-1"),
            entry("ENTITY_SHADOW", "1"), entry("RAIN_PUDDLES", "0"));

    private ShaderProfiles() {}

    public static boolean isProfile(Map<?, ?> options) {
        return DEFAULTS.keySet().equals(options.keySet());
    }

    public static boolean matches(Map<?, ?> profile, Map<?, ?> current) {
        for (String key : DEFAULTS.keySet()) {
            Object value = current.containsKey(key) ? current.get(key) : DEFAULTS.get(key);
            if (!Objects.equals(profile.get(key), value)) return false;
        }
        return true;
    }
}
