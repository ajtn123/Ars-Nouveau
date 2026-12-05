package com.hollingsworth.arsnouveau.client.patchouli;

import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.common.crafting.recipes.EnchantingApparatusRecipe;
import com.hollingsworth.arsnouveau.common.crafting.recipes.ITextOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public class NoOutputApparatusProcessor implements IComponentProcessor {
    RecipeHolder<?> holder;

    @Override
    public void setup(Level level,  IVariableProvider variables) {
        String recipeID = variables.get("recipe", level.registryAccess()).asString();
        holder = RecipeLookup.byKey(level, Identifier.tryParse(recipeID)).orElse(null);
    }

    @Override
    public IVariable process(Level level, String key) {
        if (holder == null || !(holder.value() instanceof EnchantingApparatusRecipe recipe))
            return null;
        if (key.equals("reagent"))
            return ApparatusProcessor.wrapIngredient(level, recipe.reagent());

        if (key.equals("recipe")) {
            return IVariable.wrap(holder.id().identifier().toString(), level.registryAccess());
        }
        if(recipe instanceof ITextOutput textOutput && key.equals("output")){
            return IVariable.wrap(textOutput.getOutputComponent().getString(), level.registryAccess());
        }
        if (key.equals("footer")) {
            return IVariable.wrap(recipe.result().getItem().getDescriptionId(), level.registryAccess());
        }
        return null;
    }
}

