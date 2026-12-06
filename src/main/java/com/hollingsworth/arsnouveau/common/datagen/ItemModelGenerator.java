package com.hollingsworth.arsnouveau.common.datagen;

import com.google.common.base.Preconditions;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.FamiliarRegistry;
import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.registry.PerkRegistry;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.common.items.FamiliarScript;
import com.hollingsworth.arsnouveau.common.items.Glyph;
import com.hollingsworth.arsnouveau.common.items.PerkItem;
import com.hollingsworth.arsnouveau.common.items.RitualTablet;
import com.hollingsworth.arsnouveau.common.lib.LibBlockNames;
import com.hollingsworth.arsnouveau.common.lib.LibItemNames;
import com.hollingsworth.arsnouveau.setup.registry.ItemRegistryWrapper;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

import static com.hollingsworth.arsnouveau.setup.registry.RegistryHelper.getRegistryName;

public class ItemModelGenerator extends ModelProvider {


    public ItemModelGenerator(PackOutput output) {
        super(output, ArsNouveau.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators models) {

        for (Supplier<Glyph> i : GlyphRegistry.getGlyphItemMap().values()) {
            try {
                if(i.get().spellPart.getRegistryName().getNamespace().equals(ArsNouveau.MODID))
                    flatItem(models, i.get().spellPart.getRegistryName().getPath(), spellTexture(i.get()));
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("No texture for " + i.get());
            }
        }
        for (RitualTablet i : RitualRegistry.getRitualItemMap().values()) {
            try {
                if(i.ritual.getRegistryName().getNamespace().equals(ArsNouveau.MODID))
                    flatItem(models, i.ritual.getRegistryName().getPath(), itemTexture(i));
            } catch (Exception e) {
                System.out.println("No texture for " + i);
            }
        }
        for (FamiliarScript i : FamiliarRegistry.getFamiliarScriptMap().values()) {
            try {
                if(i.familiar.getRegistryName().getNamespace().equals(ArsNouveau.MODID))
                    flatItem(models, i.familiar.getRegistryName().getPath(), itemTexture(i));
            } catch (Exception e) {
                System.out.println("No texture for " + i);
            }
         }

        for (PerkItem i : PerkRegistry.getPerkItemMap().values()) {
            try {
                if(i.perk.getRegistryName().getNamespace().equals(ArsNouveau.MODID))
                    flatItem(models, i.perk.getRegistryName().getPath(), itemTexture(i));
            } catch (Exception e) {
                System.out.println("No texture for " + i);
            }
        }


        blockItem(models, LibBlockNames.STRIPPED_AWLOG_BLUE, LibBlockNames.STRIPPED_AWLOG_BLUE);
        blockItem(models, LibBlockNames.STRIPPED_AWWOOD_BLUE, LibBlockNames.STRIPPED_AWWOOD_BLUE);
        blockItem(models, LibBlockNames.STRIPPED_AWLOG_GREEN, LibBlockNames.STRIPPED_AWLOG_GREEN);
        blockItem(models, LibBlockNames.STRIPPED_AWWOOD_GREEN, LibBlockNames.STRIPPED_AWWOOD_GREEN);
        blockItem(models, LibBlockNames.STRIPPED_AWLOG_RED, LibBlockNames.STRIPPED_AWLOG_RED);
        blockItem(models, LibBlockNames.STRIPPED_AWWOOD_RED, LibBlockNames.STRIPPED_AWWOOD_RED);
        blockItem(models, LibBlockNames.STRIPPED_AWLOG_PURPLE, LibBlockNames.STRIPPED_AWLOG_PURPLE);
        blockItem(models, LibBlockNames.STRIPPED_AWWOOD_PURPLE, LibBlockNames.STRIPPED_AWWOOD_PURPLE);
        blockItem(models, LibBlockNames.SOURCE_GEM_BLOCK, LibBlockNames.SOURCE_GEM_BLOCK);
        flatItem(models, ItemsRegistry.EXPERIENCE_GEM.getRegistryName(), itemTexture(ItemsRegistry.EXPERIENCE_GEM.get()));
        flatItem(models, ItemsRegistry.GREATER_EXPERIENCE_GEM.getRegistryName(), itemTexture(ItemsRegistry.GREATER_EXPERIENCE_GEM.get()));
        blockItem(models, LibBlockNames.RED_SBED, LibBlockNames.RED_SBED);
        blockItem(models, LibBlockNames.BLUE_SBED, LibBlockNames.BLUE_SBED);
        blockItem(models, LibBlockNames.GREEN_SBED, LibBlockNames.GREEN_SBED);
        blockItem(models, LibBlockNames.YELLOW_SBED, LibBlockNames.YELLOW_SBED);
        blockItem(models, LibBlockNames.ORANGE_SBED, LibBlockNames.ORANGE_SBED);
        blockItem(models, LibBlockNames.PURPLE_SBED, LibBlockNames.PURPLE_SBED);
        blockItem(models, LibBlockNames.AGRONOMIC_SOURCELINK, LibBlockNames.AGRONOMIC_SOURCELINK);
        blockItem(models, LibBlockNames.VOLCANIC_SOURCELINK, LibBlockNames.VOLCANIC_SOURCELINK);
        blockItem(models, LibBlockNames.VITALIC_SOURCELINK, LibBlockNames.VITALIC_SOURCELINK);
        blockItem(models, LibBlockNames.MYCELIAL_SOURCELINK, LibBlockNames.MYCELIAL_SOURCELINK);
        blockItem(models, LibBlockNames.ALCHEMICAL_SOURCELINK, LibBlockNames.ALCHEMICAL_SOURCELINK);
        blockAsItem(models, LibBlockNames.MENDOSTEEN_POD);
        blockAsItem(models, LibBlockNames.BASTION_POD);
        blockAsItem(models, LibBlockNames.FROSTAYA_POD);
        blockAsItem(models, LibBlockNames.BOMBEGRANATE_POD);
        itemUnchecked(models, ItemsRegistry.ALCHEMISTS_CROWN);
        stateUnchecked(models, LibBlockNames.POTION_DIFFUSER);
        for(String s : LibBlockNames.DECORATIVE_SOURCESTONE){
            blockItem(models, s, s);
            blockItem(models, s + "_slab", s + "_slab");
            blockItem(models, s + "_stairs", s + "_stairs");
        }
        blockItem(models, LibBlockNames.VOID_PRISM, LibBlockNames.VOID_PRISM);
        blockItem(models, LibBlockNames.FALSE_WEAVE, LibBlockNames.FALSE_WEAVE);
        blockItem(models, LibBlockNames.MIRROR_WEAVE, LibBlockNames.MIRROR_WEAVE);
        blockItem(models, LibBlockNames.GHOST_WEAVE, LibBlockNames.GHOST_WEAVE);
        blockItem(models, LibBlockNames.MAGEBLOOM_BLOCK, LibBlockNames.MAGEBLOOM_BLOCK);
        blockItem(models, LibBlockNames.SCONCE, LibBlockNames.SCONCE);
        blockItem(models, LibBlockNames.ARCHWOOD_SCONCE, LibBlockNames.ARCHWOOD_SCONCE);
        blockItem(models, LibBlockNames.SOURCESTONE_SCONCE, LibBlockNames.SOURCESTONE_SCONCE);
        blockItem(models, LibBlockNames.POLISHED_SCONCE, LibBlockNames.POLISHED_SCONCE);

        blockItem(models, LibBlockNames.RITUAL_BRAZIER, LibBlockNames.RITUAL_BRAZIER);
        blockItem(models, LibBlockNames.ITEM_DETECTOR, LibBlockNames.ITEM_DETECTOR);
        itemUnchecked(models, ItemsRegistry.WILD_HUNT);
        itemUnchecked(models, ItemsRegistry.SOUND_OF_GLASS);
        itemUnchecked(models, ItemsRegistry.JUMP_RING);
        blockItem(models, LibBlockNames.SPELL_SENSOR, LibBlockNames.SPELL_SENSOR);
        blockItem(models, LibBlockNames.SOURCEBERRY_SACK, LibBlockNames.SOURCEBERRY_SACK);
        blockItem(models, LibBlockNames.SOURCESTONE_GRATE, LibBlockNames.SOURCESTONE_GRATE);
        blockItem(models, LibBlockNames.ARCHWOOD_GRATE, LibBlockNames.ARCHWOOD_GRATE);
        blockItem(models, LibBlockNames.SMOOTH_SOURCESTONE_GRATE, LibBlockNames.SMOOTH_SOURCESTONE_GRATE);
        blockItem(models, LibBlockNames.GOLD_GRATE, LibBlockNames.GOLD_GRATE);
        blockItem(models, LibBlockNames.SOURCE_LAMP, LibBlockNames.SOURCE_LAMP);
        blockItem(models, LibBlockNames.CRAB_HAT, LibBlockNames.CRAB_HAT);
        itemUnchecked(models, ItemsRegistry.ALAKARKINOS_CHARM);
        itemUnchecked(models, ItemsRegistry.ALAKARKINOS_SHARD);
        spawnEgg(models, LibItemNames.ALAKARKINOS_SE, 0xFF3232, 0x3232FF);
        spawnEgg(models, LibItemNames.SYLPH_SE, 0x77FF33, 0xFFFB00);
        spawnEgg(models, LibItemNames.DRYGMY_SE, 0x995F40, 0xFFE633);
        spawnEgg(models, LibItemNames.STARBUNCLE_SE, 0xFFB233, 0xFFE633);
        spawnEgg(models, LibItemNames.WILDEN_GUARDIAN_SE, 0xFFFFFF, 0xFF9E00);
        spawnEgg(models, LibItemNames.WILDEN_STALKER_SE, 0x9B650C, 0xEF1818);
        spawnEgg(models, LibItemNames.WILDEN_HUNTER_SE, 0xFDFDFD, 0xCAA97F);
    }


    private void spawnEgg(ItemModelGenerators models, String name, int shell, int spots) {
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, ArsNouveau.prefix(name));
        Item item = BuiltInRegistries.ITEM.getValueOrThrow(key);
        var template = new ModelTemplate(Optional.of(ArsNouveau.prefix("item/spawn_egg")), Optional.empty());
        Identifier model = template.create(item, new TextureMapping(), models.modelOutput);
        models.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model,
                new net.minecraft.client.color.item.Constant(shell), new net.minecraft.client.color.item.Constant(spots)));
    }

    private void blockAsItem(ItemModelGenerators models, String s){
        flatItem(models, s, itemTexture(s));
    }

    private void itemUnchecked(ItemModelGenerators models, ItemRegistryWrapper<? extends Item> item){
        flatItem(models, item.getRegistryName(), itemTexture(item.get()));

    }

    private void stateUnchecked(ItemModelGenerators models, String name){
        blockItem(models, name, name);
    }


    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    private void flatItem(ItemModelGenerators models, String name, Identifier texture) {
        flatItem(models, ArsNouveau.prefix(name), texture);
    }

    private void flatItem(ItemModelGenerators models, Identifier itemId, Identifier texture) {
        Item item = BuiltInRegistries.ITEM.getValueOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, itemId));
        Identifier model = ModelTemplates.FLAT_ITEM.create(item, TextureMapping.layer0(new Material(texture)), models.modelOutput);
        models.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    private void blockItem(ItemModelGenerators models, String item, String block) {
        parentItem(models, ArsNouveau.prefix(item), ArsNouveau.prefix("block/" + block));
    }

    private void parentItem(ItemModelGenerators models, Identifier itemId, Identifier parent) {
        Item item = BuiltInRegistries.ITEM.getValueOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, itemId));
        var template = new ModelTemplate(Optional.of(parent), Optional.empty());
        Identifier model = template.create(item, new TextureMapping(), models.modelOutput);
        models.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    @Override
    public String getName() {
        return "Ars Nouveau Item Models";
    }

    private Identifier registryName(final Item item) {
        return Preconditions.checkNotNull(getRegistryName(item), "Item %s has a null registry name", item);
    }

    private Identifier registryName(final Block item) {
        return Preconditions.checkNotNull(getRegistryName(item), "Item %s has a null registry name", item);
    }

    private Identifier itemTexture(String item) {
        return ArsNouveau.prefix( "item" + "/" + item);
    }

    private Identifier itemTexture(final Item item) {
        final Identifier name = registryName(item);
        return Identifier.fromNamespaceAndPath(name.getNamespace(), "item" + "/" + name.getPath());
    }

    private Identifier itemTexture(final Block item) {
        final Identifier name = registryName(item);
        return Identifier.fromNamespaceAndPath(name.getNamespace(), "item" + "/" + name.getPath());
    }

    private Identifier spellTexture(final Item item) {
        final Identifier name = registryName(item);
        return Identifier.fromNamespaceAndPath(name.getNamespace(), "item" + "/" + name.getPath().replace("glyph_", ""));
    }
}
