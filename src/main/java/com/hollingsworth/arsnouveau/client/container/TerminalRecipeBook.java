package com.hollingsworth.arsnouveau.client.container;

import com.hollingsworth.arsnouveau.common.mixin.RecipeBookAccessor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

final class TerminalRecipeBook extends RecipeBookComponent<CraftingTerminalMenu> {
    private static final WidgetSprites FILTER_SPRITES = new WidgetSprites(
            sprite("filter_enabled"), sprite("filter_disabled"), sprite("filter_enabled_highlighted"), sprite("filter_disabled_highlighted"));
    private static final List<TabInfo> TABS = List.of(
            new TabInfo(SearchRecipeBookCategory.CRAFTING),
            new TabInfo(Items.IRON_AXE, Items.GOLDEN_SWORD, RecipeBookCategories.CRAFTING_EQUIPMENT),
            new TabInfo(Items.BRICKS, RecipeBookCategories.CRAFTING_BUILDING_BLOCKS),
            new TabInfo(Items.LAVA_BUCKET, Items.APPLE, RecipeBookCategories.CRAFTING_MISC),
            new TabInfo(Items.REDSTONE, RecipeBookCategories.CRAFTING_REDSTONE));

    private final Map<Slot, List<ItemStack>> ghostItems = new IdentityHashMap<>();
    private String searchQuery = "";

    TerminalRecipeBook(CraftingTerminalMenu menu) {
        super(menu, TABS);
    }

    private static Identifier sprite(String name) {
        return Identifier.withDefaultNamespace("recipe_book/" + name);
    }

    void setSearchQuery(String query) {
        searchQuery = query;
        var access = (RecipeBookAccessor) (RecipeBookComponent<?>) this;
        var searchBox = access.arsNouveau$getSearchBox();
        if (searchBox != null && !query.equals(searchBox.getValue())) {
            searchBox.setValue(query);
            access.arsNouveau$refreshSearch();
        }
    }

    ItemStack ghostItem(Slot slot) {
        List<ItemStack> options = ghostItems.get(slot);
        if (slot.hasItem() || options == null || options.isEmpty()) return ItemStack.EMPTY;
        int index = Mth.floor(((RecipeBookAccessor) (RecipeBookComponent<?>) this).arsNouveau$getTime() / 30f);
        return options.get(Math.floorMod(index, options.size()));
    }

    @Override
    public void toggleVisibility() {
        super.toggleVisibility();
        if (isVisible() && !searchQuery.isEmpty()) setSearchQuery(searchQuery);
    }

    @Override
    protected WidgetSprites getFilterButtonTextures() {
        return FILTER_SPRITES;
    }

    @Override
    protected Component getRecipeFilterName() {
        return Component.translatable("gui.recipebook.toggleRecipes.craftable");
    }

    @Override
    protected boolean isCraftingSlot(Slot slot) {
        return slot == menu.slots.getFirst() || menu.craftSlotList.contains(slot);
    }

    @Override
    public void slotClicked(@Nullable Slot slot) {
        if (slot != null && isCraftingSlot(slot)) ghostItems.clear();
        super.slotClicked(slot);
    }

    @Override
    protected void selectMatchingRecipes(RecipeCollection collection, StackedItemContents contents) {
        collection.selectRecipes(contents, display -> switch (display) {
            case ShapedCraftingRecipeDisplay shaped -> shaped.width() <= 3 && shaped.height() <= 3;
            case ShapelessCraftingRecipeDisplay shapeless -> shapeless.ingredients().size() <= 9;
            default -> false;
        });
    }

    @Override
    protected void fillGhostRecipe(GhostSlots ghosts, RecipeDisplay display, ContextMap context) {
        ghostItems.clear();
        Slot result = menu.slots.getFirst();
        ghosts.setResult(result, context, display.result());
        ghostItems.put(result, display.result().resolveForStacks(context));
        switch (display) {
            case ShapedCraftingRecipeDisplay shaped ->
                    PlaceRecipeHelper.placeRecipe(3, 3, shaped.width(), shaped.height(), shaped.ingredients(),
                            (ingredient, slot, x, y) -> setGhostInput(ghosts, context, ingredient, slot));
            case ShapelessCraftingRecipeDisplay shapeless -> {
                for (int slot = 0; slot < Math.min(9, shapeless.ingredients().size()); slot++) {
                    setGhostInput(ghosts, context, shapeless.ingredients().get(slot), slot);
                }
            }
            default -> {}
        }
    }

    private void setGhostInput(GhostSlots ghosts, ContextMap context, SlotDisplay ingredient, int index) {
        Slot slot = menu.craftSlotList.get(index);
        ghosts.setInput(slot, context, ingredient);
        ghostItems.put(slot, ingredient.resolveForStacks(context));
    }
}
