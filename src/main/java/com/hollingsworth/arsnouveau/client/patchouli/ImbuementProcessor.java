package com.hollingsworth.arsnouveau.client.patchouli;

import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.common.crafting.recipes.ImbuementRecipe;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public class ImbuementProcessor implements IComponentProcessor {
    RecipeHolder<? extends ImbuementRecipe> holder;

    @Override
    public void setup(Level level, IVariableProvider variables) {
        String recipeID = variables.get("recipe", level.registryAccess()).asString();
        holder = RecipeLookup.byKey(level, RecipeRegistry.IMBUEMENT_TYPE.get(), Identifier.tryParse(recipeID)).orElse(null);
    }

    @Override
    public IVariable process(Level level,  String key) {
        if (holder == null)
            return null;
        var recipe = holder.value();
        if (key.equals("reagent"))
            return ApparatusProcessor.wrapIngredient(level, recipe.input);

        if (key.equals("output")) {
            return IVariable.from(recipe.getOutput(), level.registryAccess());
        }
        if (key.equals("footer")) {
            return IVariable.wrap(recipe.getOutput().getItem().getDescriptionId(), level.registryAccess());
        }

        return null;
    }
}
