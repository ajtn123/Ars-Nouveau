package com.hollingsworth.arsnouveau.client.jei;

import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.hollingsworth.arsnouveau.client.container.IAutoFillTerminal;
import com.hollingsworth.arsnouveau.common.crafting.recipes.*;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectCrush;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static com.hollingsworth.arsnouveau.client.jei.ScryRitualRecipeCategory.SCRY_RITUAL;

@JeiPlugin
public class JEIArsNouveauPlugin implements IModPlugin {
    public static final IRecipeType<GlyphRecipe> GLYPH_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "glyph_recipe", GlyphRecipe.class);
    public static final IRecipeType<EnchantingApparatusRecipe> ENCHANTING_APP_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "enchanting_apparatus", EnchantingApparatusRecipe.class);
    public static final IRecipeType<EnchantmentRecipe> ENCHANTING_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "enchantment_apparatus", EnchantmentRecipe.class);
    public static final IRecipeType<ArmorUpgradeRecipe> ARMOR_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "armor_upgrade", ArmorUpgradeRecipe.class);

    public static final IRecipeType<ImbuementRecipe> IMBUEMENT_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "imbuement", ImbuementRecipe.class);
    public static final IRecipeType<CrushRecipe> CRUSH_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "crush", CrushRecipe.class);
    public static final IRecipeType<BuddingConversionRecipe> BUDDING_CONVERSION_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "budding_conversion", BuddingConversionRecipe.class);
    public static final IRecipeType<ScryRitualRecipe> SCRY_RITUAL_RECIPE_TYPE = IRecipeType.create(ArsNouveau.MODID, "scry_ritual", ScryRitualRecipe.class);

    @Override
    public @NotNull Identifier getPluginUid() {
        return ArsNouveau.prefix("main");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        registry.addRecipeCategories(
                new GlyphRecipeCategory(registry.getJeiHelpers().getGuiHelper()),
                new CrushRecipeCategory(registry.getJeiHelpers().getGuiHelper()),
                new ImbuementRecipeCategory(registry.getJeiHelpers().getGuiHelper()),
                new EnchantingApparatusRecipeCategory<>(registry.getJeiHelpers().getGuiHelper()),
                new ApparatusEnchantingRecipeCategory(registry.getJeiHelpers().getGuiHelper()),
                new ArmorUpgradeRecipeCategory(registry.getJeiHelpers().getGuiHelper()),
                new BuddingConversionRecipeCategory(registry.getJeiHelpers().getGuiHelper()),
                new ScryRitualRecipeCategory(registry.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registry) {
        List<GlyphRecipe> recipeList = new ArrayList<>();
        List<EnchantingApparatusRecipe> apparatus = new ArrayList<>();
        List<EnchantmentRecipe> enchantments = new ArrayList<>();
        List<CrushRecipe> crushRecipes = new ArrayList<>();
        List<ArmorUpgradeRecipe> armorUpgrades = new ArrayList<>();

        List<ImbuementRecipe> imbuementRecipes = RecipeLookup.byType(Minecraft.getInstance().level, RecipeRegistry.IMBUEMENT_TYPE.get()).stream().map(RecipeHolder::value).toList();

        List<BuddingConversionRecipe> buddingConversionRecipes = new ArrayList<>();
        List<ScryRitualRecipe> scryRitualRecipes = new ArrayList<>();

        for (Recipe<?> i : RecipeLookup.clientRecipes().stream().map(RecipeHolder::value).toList()) {
            if (i instanceof GlyphRecipe glyphRecipe) {
                recipeList.add(glyphRecipe);
            }
            if (i instanceof EnchantmentRecipe enchantmentRecipe) {
                enchantments.add(enchantmentRecipe);
            } else if (i instanceof ArmorUpgradeRecipe upgradeRecipe) {
                armorUpgrades.add(upgradeRecipe);
            } else if (i instanceof EnchantingApparatusRecipe enchantingApparatusRecipe && !enchantingApparatusRecipe.excludeJei()) {
                apparatus.add(enchantingApparatusRecipe);
            }
            if (i instanceof CrushRecipe crushRecipe) {
                crushRecipes.add(crushRecipe);
            }
            if (i instanceof BuddingConversionRecipe buddingConversionRecipe) {
                buddingConversionRecipes.add(buddingConversionRecipe);
            }
            if (i instanceof ScryRitualRecipe scryRitualRecipe) {
                scryRitualRecipes.add(scryRitualRecipe);
            }
        }
        registry.addRecipes(GLYPH_RECIPE_TYPE, recipeList);
        registry.addRecipes(CRUSH_RECIPE_TYPE, crushRecipes);
        registry.addRecipes(ENCHANTING_APP_RECIPE_TYPE, apparatus);
        registry.addRecipes(ENCHANTING_RECIPE_TYPE, enchantments);
        registry.addRecipes(IMBUEMENT_RECIPE_TYPE, imbuementRecipes);
        registry.addRecipes(ARMOR_RECIPE_TYPE, armorUpgrades);
        registry.addRecipes(BUDDING_CONVERSION_RECIPE_TYPE, buddingConversionRecipes);
        registry.addRecipes(SCRY_RITUAL_RECIPE_TYPE, scryRitualRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registry) {
        registry.addCraftingStation(GLYPH_RECIPE_TYPE, new ItemStack(BlockRegistry.SCRIBES_BLOCK));
        registry.addCraftingStation(CRUSH_RECIPE_TYPE, new ItemStack(EffectCrush.INSTANCE.glyphItem));
        registry.addCraftingStation(IMBUEMENT_RECIPE_TYPE, new ItemStack(BlockRegistry.IMBUEMENT_BLOCK));
        registry.addCraftingStation(ENCHANTING_APP_RECIPE_TYPE, new ItemStack(BlockRegistry.ENCHANTING_APP_BLOCK));
        registry.addCraftingStation(ENCHANTING_RECIPE_TYPE, new ItemStack(BlockRegistry.ENCHANTING_APP_BLOCK));
        registry.addCraftingStation(ARMOR_RECIPE_TYPE, new ItemStack(BlockRegistry.ENCHANTING_APP_BLOCK));
        registry.addCraftingStation(BUDDING_CONVERSION_RECIPE_TYPE, new ItemStack(ItemsRegistry.AMETHYST_GOLEM_CHARM));
        registry.addCraftingStation(SCRY_RITUAL_RECIPE_TYPE, RitualRegistry.getRitualItemMap().get(SCRY_RITUAL).asItem().getDefaultInstance());
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
//        registration.addRecipeClickArea(CraftingTerminalScreen.class, 100, 125, 28, 23, new IRecipeType[] { RecipeTypes.CRAFTING });
    }

    @Override
    public void registerRecipeTransferHandlers(@NotNull IRecipeTransferRegistration registration) {
        CraftingTerminalTransferHandler.registerTransferHandlers(registration);
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(DyeRecipe.class, new DyeRecipeCategory());
    }

    @Override
    public void registerIngredientAliases(@NotNull IIngredientAliasRegistration registration) {

        // for each school, add an alias for the glyph
        List<SpellSchool> schools = List.of(SpellSchools.ELEMENTAL, SpellSchools.ABJURATION, SpellSchools.CONJURATION, SpellSchools.NECROMANCY, SpellSchools.MANIPULATION, SpellSchools.ELEMENTAL_AIR, SpellSchools.ELEMENTAL_EARTH, SpellSchools.ELEMENTAL_FIRE, SpellSchools.ELEMENTAL_WATER);

        for (SpellSchool school : schools) {
            registration.addAliases(VanillaTypes.ITEM_STACK, GlyphRegistry.getGlyphItemMap().values()
                            .stream()
                            .map(Supplier::get)
                            .filter(glyph -> school.isPartOfSchool(glyph.spellPart))
                            .map(Item::getDefaultInstance)
                            .toList(),
                    school.getTextComponent().getString());
        }

    }

    private static IJeiRuntime jeiRuntime;

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        JEIArsNouveauPlugin.jeiRuntime = jeiRuntime;
    }

    static {
        IAutoFillTerminal.updateSearch.add(new IAutoFillTerminal.ISearchHandler() {

            @Override
            public void setSearch(String text) {
                if (jeiRuntime != null) {
                    if (jeiRuntime.getIngredientFilter() != null) {
                        jeiRuntime.getIngredientFilter().setFilterText(text);
                    }
                }
            }

            @Override
            public String getSearch() {
                if (jeiRuntime != null) {
                    if (jeiRuntime.getIngredientFilter() != null) {
                        return jeiRuntime.getIngredientFilter().getFilterText();
                    }
                }
                return "";
            }

            @Override
            public String getName() {
                return "JEI";
            }
        });
    }
}