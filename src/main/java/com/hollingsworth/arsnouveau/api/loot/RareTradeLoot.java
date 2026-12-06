package com.hollingsworth.arsnouveau.api.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

public final class RareTradeLoot implements LootItemFunction {
    public static final MapCodec<RareTradeLoot> CODEC = MapCodec.unit(new RareTradeLoot());

    private RareTradeLoot() {}

    @Override
    public ItemStack apply(ItemStack template, LootContext context) {
        var pool = DungeonLootTables.RARE_LOOT;
        return pool.isEmpty() ? ItemStack.EMPTY : pool.get(context.getRandom().nextInt(pool.size())).get();
    }

    @Override
    public MapCodec<RareTradeLoot> codec() {
        return CODEC;
    }
}
