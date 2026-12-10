package com.hollingsworth.arsnouveau.client.gui.buttons;


import net.minecraft.client.renderer.RenderPipelines;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public class GuiImageButton extends ANButton {

    public Identifier image;
    public int u, v, image_width, image_height;
    public Component toolTip;
    public boolean soundDisabled = false;

    public GuiImageButton(int x, int y, int w, int h, Identifier image, Button.OnPress onPress) {
        this(x, y, 0, 0, w, h, w, h, image, onPress);
    }

    public GuiImageButton(int x, int y, int u, int v, int w, int h, int image_width, int image_height, String resource_image, Button.OnPress onPress) {
        this(x, y, u, v, w, h, image_width, image_height, ArsNouveau.prefix( resource_image), onPress);
    }

    public GuiImageButton(int x, int y, int u, int v, int w, int h, int image_width, int image_height, Identifier image, Button.OnPress onPress) {
        super(x, y, w, h, Component.empty(), onPress);
        this.x = x;
        this.y = y;
        this.u = u;
        this.v = v;
        this.image_height = image_height;
        this.image_width = image_width;
        this.image = image;
    }

    public GuiImageButton withTooltip(Component toolTip) {
        this.toolTip = toolTip;
        return this;
    }


    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, image, x, y, u, v, width, height, image_width, image_height, imageColor());
    }

    protected int imageColor() {
        return 0xffffffff;
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        if (toolTip != null)
            tooltip.add(toolTip);
    }

    @Override
    public void playDownSound(SoundManager pHandler) {
        if (soundDisabled)
            return;
        super.playDownSound(pHandler);
    }
}