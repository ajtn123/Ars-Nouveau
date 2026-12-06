package com.hollingsworth.arsnouveau.common.datagen;

import com.google.common.collect.ImmutableMap;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class AtlasProvider extends SpriteSourceProvider {
    public static final Map<Block, EnumMap<ChestType, Material>> MATERIALS;

    static {
        ImmutableMap.Builder<Block, EnumMap<ChestType, Material>> builder = ImmutableMap.builder();

        builder.put(BlockRegistry.ARCHWOOD_CHEST.get(), chestMaterial("archwood"));
        MATERIALS = builder.build();
    }
    public AtlasProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, ArsNouveau.MODID);
    }

    private static EnumMap<ChestType, Material> chestMaterial(String type) {
        EnumMap<ChestType, Material> map = new EnumMap<>(ChestType.class);

        map.put(ChestType.SINGLE, new Material(ArsNouveau.prefix("model/chest/" + type + "/" + type)));
        map.put(ChestType.LEFT, new Material(ArsNouveau.prefix("model/chest/" + type + "/left")));
        map.put(ChestType.RIGHT, new Material(ArsNouveau.prefix("model/chest/" + type + "/right")));

        return map;
    }

    @Override
    protected void gather() {
        var atlas = this.atlas(net.minecraft.data.AtlasIds.CHESTS);
        MATERIALS.values().stream().flatMap(e -> e.values().stream()).map(Material::sprite)
                .forEach(resourceLocation -> atlas.addSource(new SingleFile(resourceLocation, Optional.empty())));
        atlas.addSource(new SingleFile(ArsNouveau.prefix("model/chest/archwood/archwood"),
                Optional.of(ArsNouveau.prefix("entity/chest/archwood"))));
    }
}
