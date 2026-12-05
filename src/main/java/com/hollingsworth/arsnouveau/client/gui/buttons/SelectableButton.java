package com.hollingsworth.arsnouveau.client.gui.buttons;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.resources.Identifier;

public class SelectableButton extends GuiImageButton {
    public Identifier secondImage;
    public boolean isSelected;
    public Identifier originalImage;

    public SelectableButton(int x, int y, int u, int v, int w, int h, int image_width, int image_height, Identifier resource_image, Identifier secondImage, Button.OnPress onPress) {
        super(x, y, u, v, w, h, image_width, image_height, resource_image.getPath(), onPress);
        this.secondImage = secondImage;
        this.originalImage = resource_image;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.image = isSelected ? secondImage : originalImage;
        super.renderWidget(graphics, pMouseX, pMouseY, pPartialTick);
    }
}
