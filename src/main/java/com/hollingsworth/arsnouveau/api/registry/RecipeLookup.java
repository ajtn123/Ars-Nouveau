package com.hollingsworth.arsnouveau.api.registry;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = ArsNouveau.MODID)
public final class RecipeLookup {
    private static RecipeMap clientRecipes = RecipeMap.EMPTY;

    private RecipeLookup() {
    }

    @SubscribeEvent
    public static void requestRecipes(OnDatapackSyncEvent event) {
        event.sendRecipes(RecipeType.CRAFTING);
        event.sendRecipes(RecipeRegistry.RECIPE_TYPES.getEntries().stream().<RecipeType<?>>map(DeferredHolder::get).toList());
    }

    public static void setClientRecipes(RecipeMap recipes) {
        clientRecipes = recipes;
    }

    public static <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> byType(Level level, RecipeType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return byType(serverLevel.recipeAccess(), type);
        }
        return List.copyOf(clientRecipes.byType(type));
    }

    public static List<RecipeHolder<?>> clientRecipes() {
        return List.copyOf(clientRecipes.values());
    }

    public static <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> find(Level level, RecipeType<T> type, I input) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.recipeAccess().getRecipeFor(type, input, serverLevel);
        }
        return clientRecipes.getRecipesFor(type, input, level).findFirst();
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> List<RecipeHolder<T>> byType(RecipeManager manager, RecipeType<T> type) {
        return manager.getRecipes().stream()
                .filter(holder -> holder.value().getType() == type)
                .map(holder -> (RecipeHolder<T>) holder)
                .toList();
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> Optional<RecipeHolder<T>> byKey(Level level, RecipeType<T> type, Identifier id) {
        return byKey(level, id).filter(holder -> holder.value().getType() == type).map(holder -> (RecipeHolder<T>) holder);
    }

    public static Optional<RecipeHolder<?>> byKey(Level level, Identifier id) {
        if (id == null) return Optional.empty();
        var key = ResourceKey.create(Registries.RECIPE, id);
        return level instanceof ServerLevel serverLevel
                ? serverLevel.recipeAccess().byKey(key)
                : Optional.ofNullable(clientRecipes.byKey(key));
    }
}
