package com.hollingsworth.arsnouveau.common.datagen;


import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class PlacedFeatureTagProvider extends KeyTagProvider<PlacedFeature> {
    public static TagKey<PlacedFeature> ARCHWOOD_TREES = TagKey.create(Registries.PLACED_FEATURE, ArsNouveau.prefix( "archwood_trees"));
    public static TagKey<PlacedFeature> SOURCE_BERRIES = TagKey.create(Registries.PLACED_FEATURE, ArsNouveau.prefix( "source_berries"));

    public PlacedFeatureTagProvider(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pProvider) {
        super(pOutput, Registries.PLACED_FEATURE, pProvider, ArsNouveau.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        this.tag(ARCHWOOD_TREES);
        this.tag(SOURCE_BERRIES);
    }
}
