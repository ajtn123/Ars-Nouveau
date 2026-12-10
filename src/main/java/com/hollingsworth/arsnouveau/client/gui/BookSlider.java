package com.hollingsworth.arsnouveau.client.gui;

import net.minecraft.client.renderer.RenderPipelines;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;

public class BookSlider extends ExtendedSlider {


    public BookSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, double stepSize, int precision, boolean drawString) {
        super(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, stepSize, precision, drawString);
    }

    public BookSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, boolean drawString) {
        super(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, drawString);
    }

    @Override
    protected void applyValue() {

    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;





        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ArsNouveau.prefix( "textures/gui/sound_bar.png"), this.x, this.y, 0, 0, 100, 20, this.width, this.height, net.minecraft.util.ARGB.color(this.alpha, -1));

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ArsNouveau.prefix( "textures/gui/sound_bar_knob.png"), this.x + (int) (this.value * (double) (this.width - 8)), this.y, 0, 0, 8, 20, 8, 20);
        int j = 10526880;
        guiGraphics.text(font, this.getMessage(), this.x + this.width / 4, this.y + (this.height - 32) / 2, j | Mth.ceil(this.alpha * 255.0F) << 24, false);
    }
}
