package com.hollingsworth.arsnouveau.common.crafting.recipes;

import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import java.util.List;

public class SummonRitualRecipe implements SpecialSingleInputRecipe {

    public final Ingredient augment;
    public final MobSource mobSource;
    public final int count;
    public final WeightedList<EntityType<?>> mobs;

    public SummonRitualRecipe(Ingredient augment, MobSource source, int count, WeightedList<EntityType<?>> mobs) {
        this.augment = augment;
        this.mobSource = source;
        this.count = count;
        this.mobs = mobs;
    }

    public SummonRitualRecipe(Ingredient augment, String source, int count, WeightedList<EntityType<?>> mobs) {
        this(augment, MobSource.valueOf(source), count, mobs);
    }

    public SummonRitualRecipe(Ingredient augment, MobSource source, int count) {
        this(augment, source, count, WeightedList.of());
    }

    public boolean matches(List<ItemStack> augments) {
        return augments.size() == 1 && augment.test(augments.getFirst());
    }

    @Override
    public boolean matches(SingleRecipeInput p_346065_, Level p_345375_) {
        return false;
    }

    @Override
    public RecipeSerializer<SummonRitualRecipe> getSerializer() {
        return RecipeRegistry.SUMMON_RITUAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<SummonRitualRecipe> getType() {
        return RecipeRegistry.SUMMON_RITUAL_TYPE.get();
    }


    public static final class Serializer {
        private static final Codec<WeightedList<EntityType<?>>> MOBS_CODEC =
                WeightedList.codec(BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("mob"));

        public static final MapCodec<SummonRitualRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("augment").forGetter(r -> r.augment),
                Codec.STRING.fieldOf("mobSource").fieldOf("source").forGetter(r -> r.mobSource.toString()),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(r -> r.count),
                MOBS_CODEC.fieldOf("mobs").forGetter(r -> r.mobs)
        ).apply(instance, SummonRitualRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, SummonRitualRecipe> STREAM_CODEC = CheatSerializer.create(CODEC);

        public static final RecipeSerializer<SummonRitualRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }

    public enum MobSource {
        CURRENT_BIOME,
        MOB_LIST
    }

}
