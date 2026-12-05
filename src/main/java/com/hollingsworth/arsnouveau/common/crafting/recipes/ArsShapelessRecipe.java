package com.hollingsworth.arsnouveau.common.crafting.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

public abstract class ArsShapelessRecipe extends NormalCraftingRecipe {
    private final ShapelessRecipe vanillaRecipe;
    private final List<Ingredient> ingredients;

    protected ArsShapelessRecipe(CommonInfo commonInfo, CraftingBookInfo bookInfo, ItemStackTemplate output,
                                 List<Ingredient> ingredients) {
        super(commonInfo, bookInfo);
        this.ingredients = List.copyOf(ingredients);
        vanillaRecipe = new ShapelessRecipe(commonInfo, bookInfo, output, this.ingredients);
    }

    CommonInfo commonInfo() {
        return commonInfo;
    }

    CraftingBookInfo bookInfo() {
        return bookInfo;
    }

    ItemStackTemplate result() {
        return vanillaRecipe.result();
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result().create();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return vanillaRecipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return vanillaRecipe.assemble(input);
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return vanillaRecipe.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return vanillaRecipe.display();
    }
}
