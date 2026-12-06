// Adapted from BaileyH's Nuggets 1.1.0.48 GUI helpers (CC0-1.0).
package com.hollingsworth.arsnouveau.client.gui.documentation.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

import java.util.List;

public class GuiHelpers {
    public static void drawCenteredStringNoShadow(Font font, GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, ARGB.opaque(color), false);
    }

    public static void drawItemAsIcon(ItemStack stack, GuiGraphicsExtractor graphics, int x, int y, int size, boolean decorations) {
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        float scale = size / 16f;
        pose.scale(scale, scale);
        graphics.item(stack, 0, 0);
        if (decorations) {
            graphics.itemDecorations(Minecraft.getInstance().font, stack, 0, 0);
        }
        pose.popMatrix();
    }

    public static List<ItemStack> ingredientStacks(Ingredient ingredient) {
        var level = Minecraft.getInstance().level;
        var context = level == null ? ContextMap.EMPTY : SlotDisplayContext.fromLevel(level);
        return ingredient.display().resolveForStacks(context);
    }
}
