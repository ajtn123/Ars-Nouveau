package com.hollingsworth.arsnouveau.common.datagen;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.setup.registry.APIRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber
public class ModDatagen {
    public static CompletableFuture<HolderLookup.Provider> registries;
    public static PackOutput output;
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        datagen(event);
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        datagen(event);
    }

    private static void datagen(GatherDataEvent event) {
        APIRegistry.postInit();
        output = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();
        MusicProvider music = new MusicProvider(output, provider);
        // The data lookup represents all named tags with an immutable placeholder.
        var lookup = music.getRegistryProvider().join();
        var itemLookup = lookup.lookupOrThrow(Registries.ITEM);
        CommonHooks.markComponentClassAsValid(HolderSet.emptyNamed(itemLookup, ItemTags.LOGS).getClass());
        // Datagen has no world reload to bind the default components used by recipe stacks.
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup)
                .forEach(DataComponentInitializers.PendingComponents::apply);
        ModDatagen.registries = provider;
        if (event instanceof GatherDataEvent.Client) {
            event.getGenerator().addProvider(true, new ItemModelGenerator(output));
            event.getGenerator().addProvider(true, new BlockStatesDatagen(output));
            event.getGenerator().addProvider(true, new LangDatagen(output, ArsNouveau.MODID, "en_us"));
            event.getGenerator().addProvider(true, new AtlasProvider(output, provider));
        }
        event.getGenerator().addProvider(true, new BlockTagProvider(output, provider));

        event.getGenerator().addProvider(true, new RecipeDatagen.Runner(output, provider));
        event.getGenerator().addProvider(true, new GlyphRecipeProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new ApparatusRecipeProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new DefaultTableProvider(output, provider));
        event.getGenerator().addProvider(true, new ImbuementRecipeProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new CrushRecipeProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new ItemTagProvider(output, provider));
        event.getGenerator().addProvider(true, new EntityTagProvider(output, provider));
        event.getGenerator().addProvider(true, new PlacedFeatureTagProvider(output, provider));
        event.getGenerator().addProvider(true, new PotionEffectTagProvider(output, provider));
        event.getGenerator().addProvider(true, new DyeRecipeDatagen(event.getGenerator()));

        event.getGenerator().addProvider(true, new AdvancementProvider(output, provider));
        event.getGenerator().addProvider(true, new CasterTomeProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new SummonRitualProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new BuddingConversionProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new AlakarkinosRecipeProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new ScryRitualProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new OneOffRecipesProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new DispelEntityProvider(event.getGenerator()));
        event.getGenerator().addProvider(true, new EnchantmentProvider(output, provider));
        event.getGenerator().addProvider(true, new EnchantmentProvider.EnchantmentTagsProvider(output, provider));
        event.getGenerator().addProvider(true, music);
        event.getGenerator().addProvider(true, new DamageTypesProvider(output, provider));
        event.getGenerator().addProvider(true, new DamageTypesProvider.DamageTypesTagsProvider(output, provider));
        event.getGenerator().addProvider(true, new CompostablesProvider(output, provider));

        event.getGenerator().addProvider(true, new ANCurioProvider(output, provider));

        event.getGenerator().addProvider(true, new PatchouliProvider(event.getGenerator(), provider));

        DatapackBuiltinEntriesProvider datapackProvider = new WorldgenProvider(output, provider);
        event.getGenerator().addProvider(true, datapackProvider);
        CompletableFuture<HolderLookup.Provider> lookupProvider = datapackProvider.getRegistryProvider();
        event.getGenerator().addProvider(true, new BiomeTagProvider(output, lookupProvider));
    }
}
