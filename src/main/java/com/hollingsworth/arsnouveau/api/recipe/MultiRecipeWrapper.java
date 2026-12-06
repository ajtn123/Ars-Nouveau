package com.hollingsworth.arsnouveau.api.recipe;

import com.hollingsworth.arsnouveau.api.ArsNouveauAPI;
import com.hollingsworth.arsnouveau.common.block.tile.WixieCauldronTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.brewing.BrewingRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Stores a list of recipes and provides methods to check if a given inventory contains the items needed to craft any of the recipes.
 * These recipes typically all correspond to the same output item.
 */
public class MultiRecipeWrapper implements IRecipeWrapper{

    public Set<SingleRecipe> recipes;

    public static Map<Item, MultiRecipeWrapper> RECIPE_CACHE = new HashMap<>();

    public MultiRecipeWrapper() {
        recipes = new HashSet<>();
    }

    public static MultiRecipeWrapper fromStack(ItemStack stack, Level level){
        MultiRecipeWrapper wrapper = new MultiRecipeWrapper();
        if (stack.getItem() == Items.POTION) {
            for (BrewingRecipe r : ArsNouveauAPI.getInstance().getAllPotionRecipes(level)) {
                if (ItemStack.matches(stack, r.getOutput())) {
                    List<Ingredient> list = new ArrayList<>();
                    list.add(r.getInput());
                    list.add(r.getIngredient());
                    wrapper.addRecipe(list, r.getOutput(), null);
                }
            }
        } else if (level instanceof ServerLevel serverLevel) {
            if(RECIPE_CACHE.containsKey(stack.getItem())){
                return RECIPE_CACHE.get(stack.getItem());
            }
            var displayContext = SlotDisplayContext.fromLevel(level);
            for (RecipeHolder<CraftingRecipe> holder : serverLevel.recipeAccess().recipeMap().byType(RecipeType.CRAFTING)) {
                CraftingRecipe recipe = holder.value();
                if (recipe instanceof ShapedRecipe shaped) {
                    ItemStack output = shaped.display().stream()
                            .flatMap(display -> display.result().resolveForStacks(displayContext).stream())
                            .findFirst().orElse(ItemStack.EMPTY);
                    if (output.is(stack.getItem())) {
                        for (List<Ingredient> ingredients : new ShapedHelper(shaped).possibleRecipes) {
                            wrapper.addRecipe(ingredients, output, recipe);
                        }
                    }
                } else if (recipe instanceof ShapelessRecipe shapeless && shapeless.result() != null) {
                    ItemStack output = shapeless.result().create();
                    if (output.is(stack.getItem())) {
                        wrapper.addRecipe(shapeless.placementInfo().ingredients(), output, recipe);
                    }
                }
            }
            RECIPE_CACHE.put(stack.getItem(), wrapper);
        }
        return wrapper;
    }

    @Nullable
    @Override
    public InstructionsForRecipe canCraft(Map<Item, Integer> inventory, Level world, BlockPos pos) {
        for (SingleRecipe recipe : recipes) {
            List<ItemStack> itemsNeeded = getItemsNeeded(inventory, world, pos, recipe);
            if (itemsNeeded != null) {
                return new InstructionsForRecipe(recipe, itemsNeeded);
            }
        }
        return null;
    }

    /**
     * Returns a list of items needed to craft the recipe, or null if the recipe can't be crafted.
     * This method tracks that the inventory has enough of each item to craft the recipe.
     */
    @Nullable
    public List<ItemStack> getItemsNeeded(Map<Item, Integer> inventory, Level world, BlockPos pos, SingleRecipe recipe){
        Map<Item, Integer> map = new HashMap<>(inventory);

        List<ItemStack> items = new ArrayList<>();
        var displayContext = SlotDisplayContext.fromLevel(world);
        for (int index = 0; index < recipe.recipeIngredients.size(); index++) {
            Ingredient ingredient = recipe.recipeIngredients.get(index);
            boolean liquidInput = recipe.iRecipe == null && index == 0;
            boolean foundStack = false;
            for (ItemStack stack : ingredient.display().resolveForStacks(displayContext)) {
                // Return success if we could consume this potion as a liquid from a jar
                if (liquidInput) {
                    PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
                    if (potionContents == null) continue;

                    if (potionContents.is(Potions.WATER) || WixieCauldronTile.findNeededPotion(potionContents, 300, world, pos) != null) {
                        foundStack = true;
                        break;
                    }
                    continue;
                }
                // If our inventory has the item, decrease the effective count
                if (inventory.containsKey(stack.getItem()) && map.get(stack.getItem()) > 0) {
                    map.put(stack.getItem(), map.get(stack.getItem()) - 1);
                    foundStack = true;
                    items.add(stack.copy());
                    break;
                }
            }
            if (!foundStack)
                return null;
        }
        return items;
    }


    public boolean addRecipe(List<Ingredient> recipe, ItemStack outputStack, Recipe iRecipe) {
        return recipes.add(new SingleRecipe(recipe, outputStack, iRecipe));
    }

    public boolean isEmpty(){
        return recipes.isEmpty();
    }
}
