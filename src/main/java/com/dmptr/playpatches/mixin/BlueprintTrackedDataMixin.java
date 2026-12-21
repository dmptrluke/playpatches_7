package com.dmptr.playpatches.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.blueprint.common.world.storage.tracking.TrackedDataManager;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.teamabnormals.blueprint.common.world.storage.tracking.TrackedDataManager", remap = false)
abstract class BlueprintTrackedDataMixin {
    // Discard saved effects that no longer tick, before Blueprint sends them to clients.
    @Inject(method = "onEntityJoinWorld", at = @At("HEAD"))
    private void playpatches$clearMobEffects(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof LivingEntity mob)
                || mob instanceof Player) return;

        var data = ((IDataManager) mob).getDataMap();
        if (data.isEmpty()) return;

        data.entrySet().removeIf(entry -> {
            var key = TrackedDataManager.INSTANCE.getKey(entry.getKey());
            if (key == null) return false;
            return switch (key.toString()) {
                case "savage_and_ravage:invisible_due_to_mask" -> {
                    if (Boolean.TRUE.equals(entry.getValue().getValue())) {
                        mob.setInvisible(mob.hasEffect(MobEffects.INVISIBILITY));
                    }
                    yield true;
                }
                case "windswept:cloaked", "windswept:is_freeze_converting",
                     "windswept:powder_snow_time", "windswept:freeze_convert_time" -> true;
                default -> false;
            };
        });
    }
}
