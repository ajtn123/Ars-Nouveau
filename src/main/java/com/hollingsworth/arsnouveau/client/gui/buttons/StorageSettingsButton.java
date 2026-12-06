package com.hollingsworth.arsnouveau.client.gui.buttons;

import net.minecraft.client.renderer.RenderPipelines;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class StorageSettingsButton extends StateButton{
    public StorageSettingsButton(int x, int y, int width, int height, int imageWidth, int imageHeight, int tile, Identifier texture, OnPress pressable) {
        super(x, y, width, height, imageWidth, imageHeight, tile, texture, pressable);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float pt) {
        if(this.visible){
            graphics.blit(RenderPipelines.GUI_TEXTURED, ArsNouveau.prefix( "textures/gui/storage_tab1.png"), x, y, 0, 0, 22, 13, 22, 13);
        }
        super.extractContents(graphics, mouseX, mouseY, pt);
    }
}
