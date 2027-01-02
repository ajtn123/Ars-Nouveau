package com.hollingsworth.arsnouveau.client.patchouli;


import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.common.crafting.recipes.EnchantmentRecipe;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public class EnchantmentProcessor implements IComponentProcessor {
    RecipeHolder<? extends EnchantmentRecipe> recipe;

    @Override
    public void setup(Level level, IVariableProvider variables) {
        String recipeID = variables.get("recipe", level.registryAccess()).asString();
        recipe = RecipeLookup.byKey(level, RecipeRegistry.ENCHANTMENT_TYPE.get(), Identifier.tryParse(recipeID)).orElse(null);
    }

    @Override
    public IVariable process(Level level, String key) {
        if (recipe == null)
            return null;
        var enchant = recipe.value();
        if (key.equals("enchantment")) {
            var enchantment = level.holderOrThrow(enchant.enchantmentKey);
            return IVariable.wrap(enchantment.value().description().getString(), level.registryAccess());
        }
        if (key.equals("level"))
            return IVariable.wrap(enchant.enchantLevel, level.registryAccess());

        if (key.startsWith("item")) {
            int index = Integer.parseInt(key.substring(4)) - 1;
            if (index < 0 || enchant.pedestalItems().size() <= index)
                return IVariable.from(ItemStack.EMPTY, level.registryAccess());
            Ingredient ingredient = enchant.pedestalItems().get(index);
            return ApparatusProcessor.wrapIngredient(level, ingredient);
        }

        return null;
    }
}
