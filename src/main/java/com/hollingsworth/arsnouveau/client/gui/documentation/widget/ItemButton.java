// Adapted from BaileyH's Nuggets 1.1.0.48 GUI helpers (CC0-1.0).
package com.hollingsworth.arsnouveau.client.gui.documentation.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

import java.util.List;

public class ItemButton extends BaseButton {
    public Ingredient ingredient;
    public int scale = 16;

    public ItemButton(int x, int y, int w, int h, Component text, OnPress onPress, Ingredient ingredient, Screen screen) {
        super(x, y, w, h, text, onPress);
        this.ingredient = ingredient;
    }

    public ItemButton(int x, int y, int w, int h, Component text, OnPress onPress, ItemStack stack, Screen screen) {
        this(x, y, w, h, text, onPress, DataComponentIngredient.of(false, stack), screen);
    }

    public ItemButton withScale(int scale) {
        this.scale = scale;
        return this;
    }

    private ItemStack displayedStack() {
        if (ingredient == null) {
            return ItemStack.EMPTY;
        }
        var items = GuiHelpers.ingredientStacks(ingredient);
        return items.isEmpty() ? ItemStack.EMPTY : items.get((int) ((Util.getMillis() / 1000) % items.size()));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        GuiHelpers.drawItemAsIcon(displayedStack(), graphics, getX(), getY(), scale, false);
    }

    @Override
    public void gatherTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY, List<Component> tooltip) {
        super.gatherTooltips(graphics, mouseX, mouseY, tooltip);
        ItemStack item = displayedStack();
        if (!item.isEmpty()) {
            graphics.setTooltipForNextFrame(Minecraft.getInstance().font, item, mouseX, mouseY);
        }
    }
}
