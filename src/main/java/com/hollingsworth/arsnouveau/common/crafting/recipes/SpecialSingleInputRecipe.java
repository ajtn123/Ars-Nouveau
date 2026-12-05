package com.hollingsworth.arsnouveau.common.crafting.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public interface SpecialSingleInputRecipe extends ArsMachineRecipe<SingleRecipeInput> {

    default boolean matches(ItemStack stack, Level level){
        return this.matches(new SingleRecipeInput(stack), level);
    }

    @Override
    default ItemStack assemble(SingleRecipeInput input) {
        return ItemStack.EMPTY;
    }
}
