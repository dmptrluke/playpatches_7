package com.dmptr.playpatches;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

public interface RadiationCache {
    LazyOptional<?> playpatches$radiation(Capability<?> radiation);
}
