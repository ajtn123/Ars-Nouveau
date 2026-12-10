package com.hollingsworth.arsnouveau.api.documentation.entry;

import com.hollingsworth.arsnouveau.client.ClientInfo;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.documentation.SinglePageCtor;
import com.hollingsworth.arsnouveau.api.documentation.SinglePageWidget;
import com.hollingsworth.arsnouveau.client.gui.documentation.BaseDocScreen;
import com.hollingsworth.arsnouveau.setup.registry.RegistryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.List;

public class CraftingEntry extends SinglePageWidget {

    public RecipeHolder<CraftingRecipe> recipe1;
    public RecipeHolder<CraftingRecipe> recipe2;
    public Component description;

    public CraftingEntry(RecipeHolder<CraftingRecipe> recipe1, RecipeHolder<CraftingRecipe> recipe2, Component description, BaseDocScreen parent, int x, int y, int width, int height) {
        super(parent, x, y, width, height);
        this.recipe1 = recipe1;
        this.recipe2 = recipe2;
        this.description = description;
    }

    public CraftingEntry(RecipeHolder<CraftingRecipe> recipe1, BaseDocScreen parent, int x, int y, int width, int height) {
        this(recipe1, null, null, parent, x, y, width, height);
    }

    public static SinglePageCtor create(RecipeHolder<CraftingRecipe> recipe1, Component description) {
        return (parent, x, y, width, height) -> new CraftingEntry(recipe1, null, description, parent, x, y, width, height);
    }

    public static SinglePageCtor create(RecipeHolder<CraftingRecipe> recipe1){
        return (parent, x, y, width, height) -> new CraftingEntry(recipe1, parent, x, y, width, height);
    }

    public static SinglePageCtor create(RecipeHolder<CraftingRecipe> recipe1, RecipeHolder<CraftingRecipe> recipe2){
        return (parent, x, y, width, height) -> new CraftingEntry(recipe1, recipe2, null, parent, x, y, width, height);
    }

    public static SinglePageCtor create(ItemLike item1, ItemLike item2){
        Level level = ArsNouveau.proxy.getClientWorld();
        RecipeHolder<CraftingRecipe> recipe1 = RecipeLookup.byKey(level, RecipeType.CRAFTING,  RegistryHelper.getRegistryName(item1.asItem())).orElse(null);
        RecipeHolder<CraftingRecipe> recipe2 = RecipeLookup.byKey(level, RecipeType.CRAFTING,  RegistryHelper.getRegistryName(item2.asItem())).orElse(null);
        return (parent, x, y, width, height) -> new CraftingEntry(recipe1, recipe2, null, parent, x, y, width, height);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(guiGraphics, mouseX, mouseY, partialTick);

        DocClientUtils.drawHeader(Component.translatable("block.minecraft.crafting_table"), guiGraphics, x, y, width, mouseX, mouseY, partialTick);
        if(recipe1 == null && recipe2 == null){
            return;
        }
        if(recipe1 != null) {
            drawCraftingGrid(guiGraphics, x + 14, y + 16, mouseX, mouseY, recipe1);
        }

        if(recipe2 != null) {
            drawCraftingGrid(guiGraphics, x + 14, y + 84, mouseX, mouseY, recipe2);
        }
    }

    public void drawCraftingGrid(GuiGraphicsExtractor guiGraphics, int x, int y, int mouseX, int mouseY, RecipeHolder<CraftingRecipe> recipe){
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        RecipeDisplay display = recipe.value().display().stream().findFirst().orElse(null);
        if (display == null) return;

        List<SlotDisplay> ingredients;
        int columns;
        if (display instanceof ShapedCraftingRecipeDisplay shaped) {
            ingredients = shaped.ingredients();
            columns = shaped.width();
        } else if (display instanceof ShapelessCraftingRecipeDisplay shapeless) {
            ingredients = shapeless.ingredients();
            columns = 3;
        } else {
            return;
        }

        var context = SlotDisplayContext.fromLevel(level);
        DocClientUtils.blit(guiGraphics, DocAssets.CRAFTING_ENTRY_1, x, y);
        for (int i = 0; i < ingredients.size(); i++) {
            int renderX = x + 3 + (i % columns) * 21;
            int renderY = y + 3 + (i / columns) * 21;
            List<ItemStack> choices = ingredients.get(i).resolveForStacks(context);
            if (!choices.isEmpty()) {
                ItemStack shown = choices.get((ClientInfo.ticksInGame / 20) % choices.size());
                setTooltipIfHovered(DocClientUtils.renderItemStack(guiGraphics, renderX, renderY, mouseX, mouseY, shown));
            }
        }

        List<ItemStack> results = display.result().resolveForStacks(context);
        if (!results.isEmpty()) {
            ItemStack shown = results.get((ClientInfo.ticksInGame / 20) % results.size());
            setTooltipIfHovered(DocClientUtils.renderItemStack(guiGraphics, x + 86, y + 24, mouseX, mouseY, shown));
        }
    }
}
