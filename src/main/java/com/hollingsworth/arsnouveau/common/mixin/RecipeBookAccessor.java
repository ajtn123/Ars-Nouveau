package com.hollingsworth.arsnouveau.common.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookAccessor {
    @Accessor("searchBox")
    EditBox arsNouveau$getSearchBox();

    @Accessor("time")
    float arsNouveau$getTime();

    @Invoker("checkSearchStringUpdate")
    void arsNouveau$refreshSearch();
}
