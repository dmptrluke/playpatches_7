package com.dmptr.playpatches;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import java.util.List;

public final class AnimalGoalCanceller implements MixinCanceller {
    @Override
    public boolean shouldCancel(List<String> targets, String mixin) {
        // Keep the other mods' changes to these shared goals, including feeding troughs.
        return switch (mixin) {
            case "com.faboslav.friendsandfoes.common.mixin.TemptGoalMixin",
                 "com.rosemods.windswept.core.mixin.PanicGoalMixin" -> true;
            default -> false;
        };
    }
}
