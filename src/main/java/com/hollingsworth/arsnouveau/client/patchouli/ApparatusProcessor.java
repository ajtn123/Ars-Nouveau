package com.hollingsworth.arsnouveau.client.patchouli;


import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.common.crafting.recipes.EnchantingApparatusRecipe;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

import java.util.List;

public class ApparatusProcessor implements IComponentProcessor {
    RecipeHolder<? extends EnchantingApparatusRecipe> holder;

    @Override
    public void setup(Level level, IVariableProvider variables) {
        String recipeID = variables.get("recipe", level.registryAccess()).asString();
        holder = RecipeLookup.byKey(level, RecipeRegistry.APPARATUS_TYPE.get(), Identifier.tryParse(recipeID)).orElse(null);
    }

    @Override
    public IVariable process(Level level, String key) {
        if (holder == null)
            return null;
        var recipe = holder.value();
        if (key.equals("reagent"))
            return wrapIngredient(level, recipe.reagent());

        if (key.equals("recipe")) {
            return IVariable.wrap(holder.id().identifier().toString(), level.registryAccess());
        }
        if (key.equals("output")) {
            return IVariable.from(recipe.result(), level.registryAccess());
        }
        if (key.equals("footer")) {
            return IVariable.wrap(recipe.result().getItem().getDescriptionId(), level.registryAccess());
        }

        return null;
    }

    static IVariable wrapIngredient(Level level, @Nullable Ingredient ingredient) {
        var registries = level.registryAccess();
        if (ingredient == null) {
            return IVariable.wrapList(List.of(), registries);
        }
        var variants = ingredient.display().resolveForStacks(SlotDisplayContext.fromLevel(level));
        return IVariable.wrapList(variants.stream().map(stack -> IVariable.from(stack, registries)).toList(), registries);
    }
}
