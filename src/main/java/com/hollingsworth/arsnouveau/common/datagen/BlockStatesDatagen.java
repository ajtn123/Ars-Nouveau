package com.hollingsworth.arsnouveau.common.datagen;


import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.lib.LibBlockNames;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import java.util.stream.Stream;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;


public class BlockStatesDatagen extends ModelProvider {

    public BlockStatesDatagen(PackOutput output) {
        super(output, ArsNouveau.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators models, ItemModelGenerators items) {
        registerOnlyState(models, BlockRegistry.SOURCE_GEM_BLOCK.get(), LibBlockNames.SOURCE_GEM_BLOCK);
        registerOnlyState(models, BlockRegistry.RED_SBED.get(), LibBlockNames.RED_SBED);
        registerOnlyState(models, BlockRegistry.BLUE_SBED.get(), LibBlockNames.BLUE_SBED);
        registerOnlyState(models, BlockRegistry.GREEN_SBED.get(), LibBlockNames.GREEN_SBED);
        registerOnlyState(models, BlockRegistry.YELLOW_SBED.get(), LibBlockNames.YELLOW_SBED);
        registerOnlyState(models, BlockRegistry.ORANGE_SBED.get(), LibBlockNames.ORANGE_SBED);
        registerOnlyState(models, BlockRegistry.PURPLE_SBED.get(), LibBlockNames.PURPLE_SBED);
        registerOnlyState(models, BlockRegistry.POTION_DIFFUSER.get(), LibBlockNames.POTION_DIFFUSER);
        registerOnlyState(models, BlockRegistry.AGRONOMIC_SOURCELINK.get(), LibBlockNames.AGRONOMIC_SOURCELINK);
        registerOnlyState(models, BlockRegistry.ALCHEMICAL_BLOCK.get(), LibBlockNames.ALCHEMICAL_SOURCELINK);
        registerOnlyState(models, BlockRegistry.MYCELIAL_BLOCK.get(), LibBlockNames.MYCELIAL_SOURCELINK);
        registerOnlyState(models, BlockRegistry.VITALIC_BLOCK.get(), LibBlockNames.VITALIC_SOURCELINK);
        registerOnlyState(models, BlockRegistry.VOLCANIC_BLOCK.get(), LibBlockNames.VOLCANIC_SOURCELINK);
        registerOnlyState(models, BlockRegistry.CRAB_HAT.get(), LibBlockNames.CRAB_HAT);
        for (var pot : BlockRegistry.flowerPots.entrySet()){
            registerOnlyState(models, pot.getValue(), "pots/" + LibBlockNames.Pot(pot.getKey().get().getPath()));
        }
        models.createDoor(BlockRegistry.ARCHWOOD_DOOR.get());

        registerNormalCube(models, BlockRegistry.VOID_PRISM.get(), LibBlockNames.VOID_PRISM);
        for (String s : LibBlockNames.DECORATIVE_SOURCESTONE) {
            registerNormalCube(models, BuiltInRegistries.BLOCK.getValue(ArsNouveau.prefix( s)), s);
        }
        registerNormalCube(models, BlockRegistry.MAGEBLOOM_BLOCK.get(), LibBlockNames.MAGEBLOOM_BLOCK);
        registerNormalCube(models, BlockRegistry.FALSE_WEAVE.get(), LibBlockNames.FALSE_WEAVE);
        registerNormalCube(models, BlockRegistry.GHOST_WEAVE.get(), LibBlockNames.GHOST_WEAVE);
        registerNormalCube(models, BlockRegistry.MIRROR_WEAVE.get(), LibBlockNames.MIRROR_WEAVE);

        for (String name : LibBlockNames.DECORATIVE_SOURCESTONE) {
            Block base = BuiltInRegistries.BLOCK.getValue(ArsNouveau.prefix(name));
            var texture = TextureMapping.getBlockTexture(base);
            var mapping = new TextureMapping()
                    .put(TextureSlot.SIDE, texture)
                    .put(TextureSlot.TOP, texture)
                    .put(TextureSlot.BOTTOM, texture);
            Block stair = BuiltInRegistries.BLOCK.getValue(ArsNouveau.prefix(name + "_stairs"));
            var straight = plainVariant(ModelTemplates.STAIRS_STRAIGHT.create(stair, mapping, models.modelOutput));
            var inner = plainVariant(ModelTemplates.STAIRS_INNER.create(stair, mapping, models.modelOutput));
            var outer = plainVariant(ModelTemplates.STAIRS_OUTER.create(stair, mapping, models.modelOutput));
            models.blockStateOutput.accept(BlockModelGenerators.createStairs(stair, inner, straight, outer));

            Block slab = BuiltInRegistries.BLOCK.getValue(ArsNouveau.prefix(name + "_slab"));
            var bottom = plainVariant(ModelTemplates.SLAB_BOTTOM.create(slab, mapping, models.modelOutput));
            var top = plainVariant(ModelTemplates.SLAB_TOP.create(slab, mapping, models.modelOutput));
            models.blockStateOutput.accept(BlockModelGenerators.createSlab(slab, bottom, top,
                    plainVariant(ArsNouveau.prefix("block/" + name))));
        }
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    private void registerOnlyState(BlockModelGenerators models, Block block, String registry) {
        models.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                plainVariant(ArsNouveau.prefix("block/" + registry))));
    }

    private void registerNormalCube(BlockModelGenerators models, Block block, String registry) {
        if (LibBlockNames.DIRECTIONAL_SOURCESTONE.contains(registry)) {
            models.createHorizontallyRotatedBlock(block, TexturedModel.CUBE);
        } else {
            models.createTrivialBlock(block, TexturedModel.CUBE);
        }
    }
}
