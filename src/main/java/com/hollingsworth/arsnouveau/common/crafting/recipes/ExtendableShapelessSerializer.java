package com.hollingsworth.arsnouveau.common.crafting.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.List;

public final class ExtendableShapelessSerializer {
    private ExtendableShapelessSerializer() {
    }

    public static <T extends ArsShapelessRecipe> RecipeSerializer<T> create(Constructor<T> constructor) {
        MapCodec<T> codec = RecordCodecBuilder.mapCodec(builder -> builder.group(
                Recipe.CommonInfo.MAP_CODEC.forGetter(ArsShapelessRecipe::commonInfo),
                CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(ArsShapelessRecipe::bookInfo),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(ArsShapelessRecipe::result),
                Codec.lazyInitialized(() -> Ingredient.CODEC.listOf(1, ShapedRecipePattern.getMaxWidth() * ShapedRecipePattern.getMaxHeight()))
                        .fieldOf("ingredients").forGetter(ArsShapelessRecipe::getIngredients)
        ).apply(builder, constructor::create));

        StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = StreamCodec.composite(
                Recipe.CommonInfo.STREAM_CODEC, ArsShapelessRecipe::commonInfo,
                CraftingRecipe.CraftingBookInfo.STREAM_CODEC, ArsShapelessRecipe::bookInfo,
                ItemStackTemplate.STREAM_CODEC, ArsShapelessRecipe::result,
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), ArsShapelessRecipe::getIngredients,
                constructor::create
        );
        return new RecipeSerializer<>(codec, streamCodec);
    }

    @FunctionalInterface
    public interface Constructor<T> {
        T create(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                 ItemStackTemplate output, List<Ingredient> ingredients);
    }
}
