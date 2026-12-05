package com.hollingsworth.arsnouveau.common.crafting.recipes;

import com.hollingsworth.arsnouveau.common.items.SpellBook;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BookUpgradeRecipe extends ArsShapelessRecipe {

    public BookUpgradeRecipe(String group, CraftingBookCategory category, ItemStack output, List<Ingredient> ingredients) {
        this(new CommonInfo(true), new CraftingBookInfo(category, group), ItemStackTemplate.fromNonEmptyStack(output), ingredients);
    }

    public BookUpgradeRecipe(CommonInfo commonInfo, CraftingBookInfo bookInfo, ItemStackTemplate output, List<Ingredient> ingredients) {
        super(commonInfo, new CraftingBookInfo(CraftingBookCategory.MISC, bookInfo.group()), output, ingredients);
    }

    @Override
    public @NotNull ItemStack assemble(final @NotNull CraftingInput inv) {
        final ItemStack output = super.assemble(inv);

        if (!output.isEmpty()) {
            for (int i = 0; i < inv.size(); i++) { // For each slot in the crafting inventory,
                final ItemStack ingredient = inv.getItem(i); // Get the ingredient in the slot
                if (!ingredient.isEmpty() && ingredient.getItem() instanceof SpellBook) {
                    output.applyComponents(ingredient.getComponentsPatch());
                }
            }
        }

        return output; // Return the modified output
    }

    @Override
    public @NotNull RecipeSerializer<BookUpgradeRecipe> getSerializer() {
        return RecipeRegistry.BOOK_UPGRADE_RECIPE.get();
    }
}
