package com.hollingsworth.arsnouveau.api.registry;

import com.hollingsworth.arsnouveau.common.crafting.recipes.AlakarkinosRecipe;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.*;

public class AlakarkinosConversionRegistry {

    private static List<AlakarkinosRecipe> RECIPES = List.of();
    private static Map<Block, WeightedList<AlakarkinosRecipe>> CONVERTABLE_BLOCKS_MAP = Map.of();

    public static List<AlakarkinosRecipe> getRecipes(){
        return RECIPES;
    }

    public static void reloadAlakarkinosRecipes(RecipeManager recipeManager){
        List<AlakarkinosRecipe> recipes = RecipeLookup.byType(recipeManager, RecipeRegistry.ALAKARKINOS_RECIPE_TYPE.get())
                .stream().map(RecipeHolder::value).toList();
        Map<Block, WeightedList.Builder<AlakarkinosRecipe>> builders = new HashMap<>();
        for (AlakarkinosRecipe recipe : recipes) {
            builders.computeIfAbsent(recipe.input(), ignored -> WeightedList.builder()).add(recipe, recipe.weight());
        }
        Map<Block, WeightedList<AlakarkinosRecipe>> conversions = new HashMap<>();
        builders.forEach((block, builder) -> conversions.put(block, builder.build()));
        RECIPES = recipes;
        CONVERTABLE_BLOCKS_MAP = Map.copyOf(conversions);
    }

    public static boolean isConvertable(Block block) {
        return CONVERTABLE_BLOCKS_MAP.containsKey(block);
    }

    public static @Nullable AlakarkinosRecipe getConversionResult(Block block, RandomSource random) {
        var list = CONVERTABLE_BLOCKS_MAP.get(block);
        return list == null ? null : list.getRandom(random).orElse(null);
    }
}
