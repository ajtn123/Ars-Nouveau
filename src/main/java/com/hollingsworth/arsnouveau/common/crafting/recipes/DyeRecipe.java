package com.hollingsworth.arsnouveau.common.crafting.recipes;

import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class DyeRecipe extends ArsShapelessRecipe {

    public DyeRecipe(String group, CraftingBookCategory category, ItemStack output, List<Ingredient> ingredients) {
        this(new CommonInfo(true), new CraftingBookInfo(category, group), ItemStackTemplate.fromNonEmptyStack(output), ingredients);
    }

    public DyeRecipe(CommonInfo commonInfo, CraftingBookInfo bookInfo, ItemStackTemplate output, List<Ingredient> ingredients) {
        super(commonInfo, new CraftingBookInfo(CraftingBookCategory.MISC, bookInfo.group()), output, ingredients);
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput inv) {
        ItemStack output = super.assemble(inv);
        if (!output.isEmpty()) {
            for (int i = 0; i < inv.size(); i++) { // For each slot in the crafting inventory,
                final ItemStack ingredient = inv.getItem(i); // Get the ingredient in the slot
                if (!ingredient.isEmpty() && ingredient.getItem() instanceof IDyeable) {
                    output.applyComponents(ingredient.getComponentsPatch());
                }
            }
            for (int i = 0; i < inv.size(); i++) { // For each slot in the crafting inventory,
                final ItemStack ingredient = inv.getItem(i); // Get the ingredient in the slot
                DyeColor color = DyeColor.getColor(ingredient);
                if (!ingredient.isEmpty() && color != null) {
                    if (output.getItem() instanceof IDyeable dyeable) {
                        dyeable.onDye(output, color);
                    }
                }
            }
        }
        return output;
    }

    @Override
    public @NotNull RecipeSerializer<DyeRecipe> getSerializer() {
        return RecipeRegistry.DYE_RECIPE.get();
    }

}
