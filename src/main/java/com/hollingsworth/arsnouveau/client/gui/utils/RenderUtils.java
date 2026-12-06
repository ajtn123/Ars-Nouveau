package com.hollingsworth.arsnouveau.client.gui.utils;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.client.gui.Color;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.GuiHelpers;
import com.hollingsworth.arsnouveau.setup.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class RenderUtils {
    public static void drawSpellPart(AbstractSpellPart part, GuiGraphicsExtractor graphics, int x, int y, int size,
                                     boolean transparent, int zIndex) {
        drawSpellPart(part, graphics, x, y, size, transparent);
    }

    public static void drawSpellPart(AbstractSpellPart part, GuiGraphicsExtractor graphics, int x, int y, int size,
                                     boolean transparent) {
        Identifier texture = part.getRegistryName().withPath(path -> "textures/item/" + path + ".png");
        if (transparent && Config.GUI_TRANSPARENCY.get() && Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, size, size, size, size, 0x80FFFFFF);
        } else {
            GuiHelpers.drawItemAsIcon(part.glyphItem.getDefaultInstance(), graphics, x, y, size, false);
        }
    }

    public static void drawItemAsIcon(ItemStack stack, GuiGraphicsExtractor graphics, int x, int y, int size,
                                      boolean transparent) {
        GuiHelpers.drawItemAsIcon(stack, graphics, x, y, size, false);
    }

    public static void colorBlit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int u, int v,
                                 int width, int height, int textureWidth, int textureHeight, Color color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight, color.getRGB());
    }

    public static void drawString(String key, GuiGraphicsExtractor graphics, int x, int y, int size, boolean transparent) {
        graphics.text(Minecraft.getInstance().font, Component.translatable(key), x, y, Color.WHITE.getRGB());
    }
}
