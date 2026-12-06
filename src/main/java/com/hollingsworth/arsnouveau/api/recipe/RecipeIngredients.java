package com.hollingsworth.arsnouveau.api.recipe;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

public final class RecipeIngredients {
    private RecipeIngredients() {
    }

    public static Ingredient tag(TagKey<Item> tag) {
        var items = BuiltInRegistries.ITEM;
        // Data generation can serialize the tag reference before its contents are bound.
        return Ingredient.of(items.get(tag).orElseGet(() -> HolderSet.emptyNamed(items, tag)));
    }
}
