package com.hollingsworth.arsnouveau.api.recipe;

import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

public final class RecipeIngredients {
    private static final HolderLookup.RegistryLookup<Item> TAG_REFERENCES = new RegistrySetBuilder()
            .build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
            .lookupOrThrow(Registries.ITEM);

    private RecipeIngredients() {
    }

    /** Matching item types, including custom ingredients that do not expose a vanilla holder set. */
    public static Stream<Holder<Item>> itemHolders(Ingredient ingredient) {
        var custom = ingredient.getCustomIngredient();
        return custom == null ? ingredient.getValues().stream() : custom.items();
    }

    public static Ingredient tag(TagKey<Item> tag) {
        var items = BuiltInRegistries.ITEM;
        // Data generation can serialize the tag reference before its contents are bound.
        return Ingredient.of(items.get(tag).orElseGet(() -> TAG_REFERENCES.getOrThrow(tag)));
    }
}
