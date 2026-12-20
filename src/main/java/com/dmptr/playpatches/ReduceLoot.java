package com.dmptr.playpatches;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

final class ReduceLoot extends LootModifier {
    private static final Codec<ReduceLoot> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance)
                    .and(Codec.floatRange(0, 1).fieldOf("removal_chance").forGetter(modifier -> modifier.chance))
                    .apply(instance, ReduceLoot::new));

    private final float chance;

    static void register(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                ResourceLocation.parse("playpatches:reduce_loot"), () -> CODEC);
    }

    private ReduceLoot(LootItemCondition[] conditions, float chance) {
        super(conditions);
        this.chance = chance;
    }

    @Override
    public Codec<ReduceLoot> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.removeIf(ItemStack::isEmpty);
        if (loot.size() < 2) {
            return loot;
        }

        // If every roll is removed, restore a random stack so loot table order gives no item an advantage.
        var random = context.getRandom();
        var fallback = loot.get(random.nextInt(loot.size()));
        loot.removeIf(stack -> random.nextFloat() < chance);
        if (loot.isEmpty()) {
            loot.add(fallback);
        }
        return loot;
    }
}
